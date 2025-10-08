(ns hyperphor.nflame.components.kb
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
            [hyperphor.nflame.sources.datomic :as datomic]
            )
  )

(defmethod h/exec :kb
  [_ id q]
  (let [q (read-string q)]
    (prn :q q)
    (datomic/run-query q)
    ))



