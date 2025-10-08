(ns hyperphor.nlflame.components.kb
  (:require [re-frame.core :as rf]
            [com.hyperphor.way.draggable :as d]
            [com.hyperphor.way.web-utils :as wu]
            [com.hyperphor.way.api :as api]
            ))

;;; query in, dataset out

(defn view
  [id]                                  ;TODO args
  (let [value @(rf/subscribe [:pin id :in])]
    [d/draggable-widget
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
      }]))

(rf/reg-event-db
 :kb-query
 (fn [db [_ id query-text]]
   (api/ajax-get
    "/api/exec"
    {:params {:type :kb :id id :query query-text}
     :handler (fn [response] (rf/dispatch [:kb id response]))})
   #_(assoc-in db [:qbox id :spin?] true)
   db))
