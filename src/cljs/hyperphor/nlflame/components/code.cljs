(ns hyperphor.nlflame.components.code
  (:require [re-frame.core :as rf]
            [clojure.pprint :as pprint]            
            [com.hyperphor.way.draggable :as d]
            ))

(defn view
  [id]
  (let [value @(rf/subscribe [:pin id :in])]
    [d/draggable-widget
     {:id "code"
      :title "Generated Code"
      :content
      (when value
        [:pre.m-3
         (with-out-str (pprint/pprint value))])
      ; :initial-x 500
      ; :initial-y 350
      :width "450px"
      :height "500px"}]))








