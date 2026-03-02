(ns hyperphor.nlflame.pimento
  (:require [hyperphor.nlflame.components.qbox :as qbox]
            [hyperphor.nlflame.components.markdown :as md]
            [hyperphor.nlflame.pins :as p]
            )
  )

(defn ui
  []
  [:div
   [:h1 "Pimento"]
   [qbox/view :pquery :title "Ask"]
   [md/view :md :initial-y 300 :title "Answer"]
   (p/wire :nlq :markdown :md :in)
   ])
