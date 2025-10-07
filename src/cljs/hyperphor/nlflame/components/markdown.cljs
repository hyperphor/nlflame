(ns hyperphor.nlflame.components.markdown
  (:require [re-frame.core :as rf]
            [clojure.pprint :as pprint]            
            [com.hyperphor.way.draggable :as d]
            ["markdown-it" :as MarkdownIt]
            ))

;; Initialize markdown-it with options
(def md (MarkdownIt. #js {:html true
                          :linkify true
                          :typographer true}))

;; Convert markdown to HTML and render safely
(defn markdown->html [text]
  (.render md text))

(defn markdown-content [text]
  [:div {:dangerouslySetInnerHTML {:__html (markdown->html text)}}])

(defn view
  [id]
  (let [value @(rf/subscribe [:pin id :in])]
    [d/draggable-widget
     {:id "code"
      :title "Explanation "
      :content
      (when value
        [markdown-content value])
      ; :initial-x 500
      ; :initial-y 350
      :width "450px"
      :height "500px"}]))








