(ns hyperphor.nlflame.components.code
  (:require [re-frame.core :as rf]
            [clojure.pprint :as pprint]            
            [com.hyperphor.way.draggable :as d]
            ))

(defn view
  [id]                                  ;TODO args
  (let [value @(rf/subscribe [:pin id :in])]
    (when value
      (rf/dispatch [:set-pin id :out value])) ;TODO eventually allow editing, so out may be different
    [d/draggable-widget
     {:id "code"
      :title "Generated Code"
      :content
      (when value
        [:pre.m-3
         (with-out-str (pprint/pprint value))])
      :width "450px"
      :height "500px"}]))
