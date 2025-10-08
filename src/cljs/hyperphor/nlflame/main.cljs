(ns hyperphor.nlflame.main
  (:require
   [hyperphor.nlflame.components.nlquery :as nlq]
   [hyperphor.nlflame.components.qbox :as qbox]
   [hyperphor.nlflame.components.code :as code]
   [hyperphor.nlflame.components.markdown :as md]
   [hyperphor.nlflame.components.grid :as grid]
   [hyperphor.nlflame.components.kb :as kb]
   [hyperphor.nlflame.pins :as p]
   ))

(defn ui
  []
  [:div {:style {:position "relative" :height "100vh" :background "#f8f9fa"}}
   #_ [nlq/view]
   [qbox/draggable-ui :nlq]
   [code/view :code]
   [md/view :md]
   [kb/view :kb]
   [grid/view :grid]
   (p/wire :nlq :datomic :code :in)
   (p/wire :nlq :markdown :md :in)
   (p/wire :code :out :kb :in)
   (p/wire :kb :out :grid :in)
   ]
  )
