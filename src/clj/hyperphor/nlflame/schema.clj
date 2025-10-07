(ns hyperphor.nlflame.schema
  (:require [com.hyperphor.way.config :as config]
            [org.candelbio.alzabo.schema :as s]
            [org.candelbio.multitool.core :as u]
            )
  )

(u/def-lazy schema
  (s/read-schema (config/config :schema)))

(defn datomic-schema
  []
  [])                                   ;TODO





