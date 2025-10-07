(ns hyperphor.nlflame.main
  (:require
   [hyperphor.nlflame.components.nlquery :as nlq]
   [hyperphor.nlflame.components.qbox :as qbox]
   [hyperphor.nlflame.components.code :as code]
   [hyperphor.nlflame.components.markdown :as md]
   [hyperphor.nlflame.pins :as p]
   ))

(defn ui
  []
  [:div {:style {:position "relative" :height "100vh" :background "#f8f9fa"}}
   #_ [nlq/view]
   [qbox/draggable-ui :foo]
   [code/view :bar]
   [md/view :md]
   (p/wire :foo :datomic :bar :in)
   (p/wire :foo :markdown :md :in)
   ]
  )
