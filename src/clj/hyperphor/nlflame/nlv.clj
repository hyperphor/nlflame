(ns hyperphor.nlflame.nlv
  (:require [org.candelbio.multitool.core :as u]
            [org.candelbio.multitool.cljcore :as ju]
            [environ.core :as env]
            [clojure.data.json :as json]
            [clojure.string :as str]
            [taoensso.timbre :as log]
            [clojure.walk :as walk]
            [clojure.pprint :as pprint]
            [clojure.java.io :as io]
            [org.candelbio.alzabo.llm :as llm] ;iffy but why not
            [hyperphor.nlflame.schema :as s]
            [hyperphor.nlflame.handler :as h]
            ))







;;; Transform data to more natural field names for Vega
;;; Claude generated
(defn naturalize-data
  [data]
  (map (fn [row]
         (reduce-kv (fn [acc k v]
                      (let [natural-key (if (keyword? k)
                                          (let [name-str (name k)]
                                            (if (str/includes? name-str "|")
                                              (keyword (last (str/split name-str #"\|")))
                                              k))
                                          k)
                            natural-val (cond
                                          (and (map? v) (:db|ident v))
                                          (last (str/split (name (:db|ident v)) #"/"))
                                          
                                          (vector? v)
                                          (mapv (fn [item]
                                                  (if (and (map? item) (:db|ident item))
                                                    (last (str/split (name (:db|ident item)) #"/"))
                                                    item)) v)
                                          
                                          :else v)]
                        (assoc acc natural-key natural-val)))
                    {} row))
       data))

;;; Claude generated
(defn viz-generate-with-data
  [nl data]
  (let [natural-data (naturalize-data data)
        sample-data (take 5 natural-data)
        field-names (keys (first natural-data))]
    (-> (llm/run-chat-completion
         {:model "gpt-4o"
          :messages [{:role :system :content "you are a computational cancer biologist and data visualization expert."}
                     {:role :user :content (str "Create a Vega-Lite visualization for: " nl)}
                     {:role :user :content (str "Available data fields: " field-names)}
                     {:role :user :content (str "Sample data: " (json/write-str sample-data))}
                     ;;; {:role :user :content (str "Example visualizations: " (json/write-str examples/viz-examples))}
                     {:role :system :content "Return only the Vega-Lite JSON specification in a code block. Use field names without prefixes."}]
          :stream false})
        (get-in [:choices 0 :message :content])
        llm/extract-json)))

(defn viz-generate
  [nl]
  (-> (llm/run-chat-completion
       {:model "gpt-4o"
        :messages [{:role :system :content "you are a computational cancer biolologist and graph ontologist. "}
                   {:role :user :content (str "Please translate this data visualization to a JSON Vega Lite specification without comments. Include the Vega Lite spec in a code block." nl)}
                   ;; {:role :user :content (str "Sample specifications " (json/write-str examples/viz-examples))}

                   ;; Does this make sense for vega? not sure
                   {:role :system :content (str "Use this datomic schema: " (print-str @s/datomic-schema))}
                   ]
        :stream false})
      (get-in [:choices 0 :message :content])
      llm/extract-json))                ;TODO if json malformatted it rturens it as astring, never what you want

(defn viz-endpoint
  [nl]
  (viz-generate nl))

(comment
  (viz-generate "show a histogram of collection sites, color by race")

  (naturalize-data [{:subject|age 45 :subject|race {:db|ident :subject-race-enum/asian}}])

  (viz-endpoint "show a histogram of collection sites, color by cancer type")

  )


(defmethod h/exec :nlv
  [id q]
  (viz-endpoint q))
