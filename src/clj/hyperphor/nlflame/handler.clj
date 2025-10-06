(ns hyperphor.nlflame.handler
  (:require [compojure.core :refer [defroutes context GET POST make-route routes]]
            [com.hyperphor.way.handler :as wh]
            [com.hyperphor.way.views.html :as html]
            [ring.util.response :as response]
            #_ [org.parkerici.okc.nlq.generate :as nlq]
            #_ [org.parkerici.okc.nlq.visgen :as visgen]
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

#_
(defroutes api-routes
  ;; Could maybe be done under data, but seems kind of different
  (context "/api" []
    (context "/qbox" []
      (GET "/query" [id query] (wh/content-response (qbox-endpoint id query))))
    ;; TODO soon to be OBSO
    (GET "/nlquery" [query] (wh/content-response (nlq/endpoint query)))
    (GET "/nlrequery" [datalog] (wh/content-response (nlq/requery-endpoint datalog)))
    (GET "/nlviz" [query] (wh/content-response (visgen/viz-endpoint query)))))

(defroutes api-routes
  )

(defn app
  []
  (wh/app site-routes api-routes))

