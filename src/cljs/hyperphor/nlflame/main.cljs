(ns hyperphor.nlflame.main
  (:require
   [hyperphor.nlflame.components.qbox :as qbox]
   [hyperphor.nlflame.components.code :as code]
   [hyperphor.nlflame.components.markdown :as md]
   [hyperphor.nlflame.components.grid :as grid]
   [hyperphor.nlflame.components.vega :as vega]
   [hyperphor.nlflame.components.kb :as kb]
   [hyperphor.nlflame.pins :as p]
   [com.hyperphor.way.ui.config :as config]
   ))

(defn ui
  []
  [:div {:style {; :position "relative"
                 :height "2000px"
                 :width "100%"
                 :position "relative"
                 :background "#f8f9fa"}}
   #_ [nlq/view]
   [qbox/view :nlq :examples (config/config :examples :datomic)]
   [code/view :code :initial-y 300]
   [md/view :md :initial-y 600]
   [kb/view :kb :initial-x 500]
   [grid/view :grid :initial-x 500 :initial-y 250 :width 800]

   (p/wire :nlq :datomic :code :in)
   (p/wire :nlq :markdown :md :in)
   (p/wire :code :out :kb :in)
   (p/wire :kb :out :grid :in)

   ;; Viz

   [qbox/view :nlv
    :title "NL Visualization"
    :examples (config/config :examples :vega)
    :initial-x 500 :initial-y 800]
    (vega/view :vega :initial-x 1000 :initial-y 800)
   (p/wire :kb :out :vega :data)
   (p/wire :nlv :viz-spec :vega :viz-spec)
   ]
  )
