(ns hyperphor.nlflame.core
  (:gen-class)
  (:require [com.hyperphor.way.server :as server]
            [com.hyperphor.way.config :as config]
            [hyperphor.nlflame.handler :as handler]
            [org.candelbio.multitool.cljcore :as ju]
            [taoensso.timbre :as log]
            [environ.core :as env]
            hyperphor.nlflame.nlq
            hyperphor.nlflame.nlv
            hyperphor.nlflame.components.kb
            )
  (:import [org.apache.commons.codec Charsets]
           [org.apache.commons.codec.binary Base64]))


;;; → way
(defn base64-decode
  [base64-str]
  (-> base64-str
      Base64/decodeBase64
      (String. Charsets/UTF_8)
      ))

#_
(defn heroku-deploy-hack
  []
  (if-let [creds (env/env :google-credentials)]
    (do
      (spit "google-credentials.json" (base64-decode creds))
      (datomic/init-client-hosted))
    (datomic/init-client-local)))


;;; TODO needs to reset lazy schema vars, possibly other things
(defn -main
  [& args]
  (let [port (or (first args) "2282")
        config (or (second args) "config.edn")]
    (config/read-config config)
    (let [port (or port (env/env :port) )]
      (log/info "Starting server on port" port)
      #_ (heroku-deploy-hack)
      (server/start (Integer. port) (handler/app))
      ;; Smart enough to be a no-op on server
      (ju/open-url (format "http://localhost:%s" port))
      )))
