(ns hyperphor.nlflame.main
  (:require
   [hyperphor.nlflame.components.nlquery :as nlq]
   ))

(defn ui
  []
  [nlq/view]
  )
