(ns hyperphor.nlflame.handler
  (:require [compojure.core :refer [defroutes context GET POST make-route routes]]
            [com.hyperphor.way.handler :as wh]
            [com.hyperphor.way.views.html :as html]
            [ring.util.response :as response]
            #_ [org.parkerici.okc.nlq.generate :as nlq]
            #_ [org.parkerici.okc.nlq.visgen :as visgen]
            hyperphor.nlflame.nlq
            hyperphor.nlflame.components.kb
            )
  )

(defroutes site-routes
  ;; None needed for now, it's all SPA
  )

#_
(defn qbox-endpoint
  [id query]
  (case (keyword id)                              ;TODO methodize I guess
    :qgen (nlq/endpoint query)
    :vizq (visgen/viz-endpoint query)))

;;; query I guess could be a string or a map
(defmulti exec (fn [type id query] (keyword type)))

(defmethod exec :default
  [type id query]
  (throw (ex-info "No handler" {:id id :type type :query query})))

(defroutes api-routes
  ;; Could maybe be done under data, but seems kind of different
  (context "/api" []
    (GET "/exec" [type id query]
      (wh/content-response
       (exec (keyword type) (keyword id) query)))))

(defn app
  []
  (wh/app site-routes api-routes))

