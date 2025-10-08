(ns hyperphor.nflame.sources.datomic
  (:require [datomic.client.api :as d]
            [org.candelbio.multitool.core :as u]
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
            [com.hyperphor.way.config :as c]
            )
  )

(def client (atom nil))

(defn- init-client
  []
  (reset! client
          (d/client (c/config :source :datomic)))
  )

(defn var-object-valued?
  [var query]
  ;; Pull out where clauses, including those hiddein in (or ..) or other operators
  (let [wheres (u/walk-collect #(when (and (vector? %) (keyword? (second %))) %) (:where query))]
    (or (some #(= (first %) var) wheres)
        (let [att (second (u/some-thing #(= (nth % 2) var) wheres))]
          (and att
               (= :db.type/ref (get-in @s/datomic-schema-indexed [att :db/valueType])))))))

;;; TODO gen from schema
(def pull-spec
   '[*
     {:sample/subject [:subject/id :db/id]}
     {:transcript-measurement/sample [:sample/id :db/id]}
     ])

(defn pullify
  [q]
  (update q :find
          #(map (fn [var]
                  (if (and (symbol? var) ;; sometimes the queries already have pulls, so this breaks things
                           (var-object-valued? var q))
                    (list 'pull var pull-spec)
                    var))
                %)))

;;; eg ?gene-name → :gene-name
(defn var->attribute
  [var]
  (-> var
      name
      (subs 1)                          ;Strip off the ?
      keyword))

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

;;; Run over results 
(defn augment
  [{:keys [order-by limit find]} results]
  (let [results (if (string? (first results)) ;TODO TEMP HACK but should generalize for any string-valued result.
                  (map (fn [s] {(var->attribute (first find)) s}) results)
                  results)
        results (if order-by (augment-sort order-by results) results)
        results (if limit (augment-limit limit results) results)]
    results))

(defn q
  [q]
  (let [conn (d/connect @client {:db-name "okc"})]
    (d/q q (d/with-db conn))
    ))

(defn q1
  [query]
  (map first (q query)))

(defn strip-in
  [q]
  (dissoc q :in))

(defn run-query
  [query]
  (->> query
       pullify
       strip-in
       q1
       (augment query)
       )
  )
