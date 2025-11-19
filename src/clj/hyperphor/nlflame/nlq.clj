(ns hyperphor.nlflame.nlq
  (:require [org.candelbio.multitool.core :as u]
            [org.candelbio.multitool.cljcore :as ju]
            [environ.core :as env]
            [clojure.data.json :as json]
            [clojure.string :as str]
            [taoensso.timbre :as log]
            [clojure.walk :as walk]
            [clojure.pprint :as pprint]
            [clojure.java.io :as io]
            [hyperphor.alzabo.llm :as llm] ;iffy but why not
            [hyperphor.nlflame.schema :as s]
            [hyperphor.nlflame.handler :as h]
            [com.hyperphor.way.config :as config]
            ))


(defn extract-clojure
  [s]
  (try 
    (let [[type code text] (llm/extract-code s)]
      (if code #_ (contains? #{:clojure :clj :edn} type) ;in gpt-5 it tends to not label as clojure
          (let [code (or (:query code) code)]            ;unwrap if generation does {:query ..,.}
            [(read-string code) text])
          [nil s]
          ))
    (catch Exception e                  ;TODO redundant with the with-ex machinery now?
      [nil (str s e)])))    

(defn generate
  [nl]
  (-> (llm/run-chat-completion
       {:model "gpt-4o"
        :messages [{:role :system :content "you are a computational cancer biolologist and graph ontologist. "}
                   {:role :user :content (str "Please translate this query to Datomic. include the datomic code in a code block. Just the query itself, in map syntax, not the call or arguments. The query should return entities: " nl)}
                   #_ {:role :user :content (str "Sample queries: " (filter :datomic examples/examples))}
                   {:role :system :content (str "Use this datomic schema: " (print-str @s/datomic-schema))}
                   ]
        :stream false})
      (get-in [:choices 0 :message :content])
      extract-clojure))

(u/def-lazy examples-idx
  (u/index-by :nl (config/config :examples :datomic)))


(defn generate-or-canned
  [nl]
  (if-let [datomic (get-in @examples-idx [nl :datomic])]
    [datomic "from examples"]
    (generate nl)))

(defmethod h/exec :nlq
  [id q]
  (generate-or-canned q))

