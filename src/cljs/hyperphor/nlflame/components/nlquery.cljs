(ns hyperphor.nlflame.components.nlquery
  (:require [com.hyperphor.way.draggable :as d]
            ))

(defn view
  []
  [d/draggable-widget
   {:id "note"
    :title "NL Query"
    :content [:textarea]
    :initial-x 500
    :initial-y 350
    :width "250px"}])





