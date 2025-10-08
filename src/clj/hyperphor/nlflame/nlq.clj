(ns hyperphor.nlflame.nlq
  (:require [org.candelbio.multitool.core :as u]
            [org.candelbio.multitool.cljcore :as ju]
            [environ.core :as env]
            [clojure.data.json :as json]
            [clojure.string :as str]
            [taoensso.timbre :as log]
            [clojure.walk :as walk]
            #_[org.parkerici.okc.nlq.examples :as examples]
            #_ [org.parkerici.okc.datomic :as datomic]
            #_ [org.parkerici.okc.bigquery :as bq]
            [clojure.pprint :as pprint]
            [clojure.java.io :as io]
            [org.candelbio.alzabo.llm :as llm] ;iffy but why not
            [hyperphor.nlflame.schema :as s]
            [hyperphor.nlflame.handler :as h]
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

(defn generate-or-canned
  [nl]
  (if-let [datomic false #_ (get-in examples/examples-idx [nl :datomic])]
    [datomic "canned"]
    (generate nl)))

(defmethod h/exec :qbox
  [_ id q]
  (generate-or-canned q))


;;; → multitool!
(defn icompare
  [a b]
  (compare b a))

;;; This is a weak version of ordering, but should suffice for our purposes
;;; Assumes results set is single-valued and stripped of the vector
;;; TODO should probably take multiple clauses
(defn augment-sort
  [[field dir] results]
  (sort-by field (if (= dir :desc) icompare compare) results))

(defn augment-limit
  [limit results]
  (take limit results))

;;; eg ?gene-name → :gene-name
(defn var->attribute
  [var]
  (-> var
      name
      (subs 1)                          ;Strip off the ?
      keyword))

;;; Run over results 
(defn augment
  [{:keys [order-by limit find]} results]
  (let [results (if (string? (first results)) ;TODO TEMP HACK but should generalize for any string-valued result.
                  (map (fn [s] {(var->attribute (first find)) s}) results)
                  results)
        results (if order-by (augment-sort order-by results) results)
        results (if limit (augment-limit limit results) results)]
    results))

;;; TODO sometimes wrapped in {:query ...}, should undo that
(defn run-query
  [query]
  (->> query
       pullify
       strip-in
       org.parkerici.okc.datomic/q1
       (augment query)
       )
  )

(defn walk-remap
  [map form]
  (clojure.walk/postwalk #(get map % %) form))

(defn- with-ex-clause
  [acc-sym vars [var form]]
  (let [var-map (zipmap vars (map (fn [v] `(get @~acc-sym ~v)) vars))
        trans-form (walk-remap var-map form)
        res-sym (gensym "res")]
    (if (sequential? var)
      `(let [~res-sym ~trans-form]
         ~@(map (fn [var i] (with-ex-clause acc-sym vars [var `(nth ~res-sym ~i)]))
                var (range))) 
      `(swap! ~acc-sym assoc ~var ~trans-form))))

;;; → Multitool.
;;; Man this was a pain. Clojure really hates for you to use macros
(defmacro with-ex
  [& body]
  (let [clauses (partition 2 body)
        vars (set (flatten (map first clauses)))
        acc-sym (gensym "acc")]
    `(let [~acc-sym (atom {})]
       (try
         ~@(map (partial with-ex-clause acc-sym vars) clauses)
         @~acc-sym
         (catch Exception e#
           (assoc @~acc-sym :error e#))))))

;;; Debug
(def last-response (atom nil))

;;; TODO why not store in datomic, jeeze
(defn record
  [response-object]
  (reset! last-response response-object)
  (let [to-save
        (-> response-object
            (update :error #(when % (print-str %)))
            (update :results #(pr-str (take 2 %)))
            (update :query str)
            (assoc :datetime (bq/bq-time (ju/now))))]
    #_ (log/info "NLQ" to-save)            ;why not
    (bq/add-row "pici-dev"
                (bq/table-named (bq/dataset-named "pici-dev" "radiohead") "nlq-log")
                (u/map-keys name to-save))))
      







(defn endpoint
  [nl]
  (let [response-object
        (with-ex
          :nl nl
          [:query :text] (generate-or-canned :nl)
          :results (run-query :query))
        ]
    (record response-object)
    (update response-object :error #(when % (print-str %)))))

(defn requery-endpoint
  [datalog]
  (-> (with-ex
        :query (read-string datalog)
        :results (run-query :query))
      (update :error #(when % (print-str %)))))
      
(defn validate-examples
  []
  (doseq [{:keys [datomic nl]} examples/examples]
    (when datomic
      (try
        (run-query datomic)
        (catch Exception e
          (prn :bad nl)
          (print e))))))







