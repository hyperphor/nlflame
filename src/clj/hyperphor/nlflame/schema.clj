(ns hyperphor.nlflame.schema
  (:require [com.hyperphor.way.config :as config]
            [org.candelbio.alzabo.schema :as s]
            [org.candelbio.alzabo.datomic :as ad]
            [org.candelbio.multitool.core :as u]
            )
  )

(u/def-lazy schema
  (s/read-schema (config/config :schema)))

(u/def-lazy datomic-schema
  (ad/datomic-schema @schema))

(u/def-lazy datomic-schema-indexed
  (u/index-by :db/ident @datomic-schema))








