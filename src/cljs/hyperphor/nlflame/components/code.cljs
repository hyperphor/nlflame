(ns hyperphor.nlflame.components.code
  (:require [re-frame.core :as rf]
            [clojure.pprint :as pprint]            
            [com.hyperphor.way.draggable :as d]
            ))

(defn view
  [id sub]
  (let [value @(rf/subscribe sub)]
    [d/draggable-widget
     {:id "code"
      :title "Generated Code"
      :content
      (when value
        [:pre.m-3
         (with-out-str (pprint/pprint value))])
      :initial-x 500
      :initial-y 350
      :width "250px"}]))


(rf/reg-sub
 :code-test
 (fn [_ _]
   {:this {:is "a test"}
    :dontcha :know}))





