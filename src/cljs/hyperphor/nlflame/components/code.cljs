(ns hyperphor.nlflame.components.code
  (:require [re-frame.core :as rf]
            [clojure.pprint :as pprint]            
            [hyperphor.nlflame.way.draggable :as d]
            ))

(defn view
  [id & {:keys [] :as args}]
  (let [value @(rf/subscribe [:pin id :in])]
    (when value
      (rf/dispatch [:set-pin id :out value])) ;TODO eventually allow editing, so out may be different
    [d/draggable-widget
     (merge
      {:id id
       :title "Generated Code"
       :content
       (when value
         [:pre.m-3
          (with-out-str (pprint/pprint value))])
       :width "450px"
       :height "500px"}
      args)]))
