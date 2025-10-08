(ns hyperphor.nlflame.components.kb
  (:require [re-frame.core :as rf]
            #_[com.hyperphor.way.draggable :as d]
            [hyperphor.nlflame.way.draggable :as d]
            [com.hyperphor.way.web-utils :as wu]
            [com.hyperphor.way.api :as api]
            ))

;;; TODO should run automatically on new input
;;; query in, dataset out

(defn view
  [id & {:keys [] :as args}]
  (let [value @(rf/subscribe [:pin id :in])]
    [d/draggable-widget
     (merge
      {:id :kb
      :title "Knowledge Base"
      :content
      (when value
        [:div.hstack.m-3
         [:button.btn.btn-primary
          {:on-click #(rf/dispatch [:kb-query id value])
           :style {:margin-right "3px"}} "Go"]
         (when @(rf/subscribe [:qbox-spin? id]) ;TODO componentize
           [wu/spinner 2])])
      :width "450px"
      :initial-x 500
      :initial-y 0                      ;TODO not working
       }
      args)]))

(rf/reg-event-db
 :kb-query
 (fn [db [_ id query-datomic]]
   (api/ajax-get
    "/api/exec"
    {:params {:type :kb :id id :query (str query-datomic)} ;TODO use transit
     :handler (fn [response] (rf/dispatch [:kb-response id response]))})
   #_(assoc-in db [:qbox id :spin?] true)
   db))

(rf/reg-event-db
 :kb-response
 (fn [db [_ id query-results]]
   (rf/dispatch [:set-pin id :out query-results]) ;TODO no need for event, should be a fn
   db))


