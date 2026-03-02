(ns hyperphor.nlflame.core
  (:require
   [hyperphor.way.tabs :as tabs]
   [hyperphor.way.ui.init :as init]
   [hyperphor.way.flash :as flash]
   [hyperphor.way.modal :as modal]
   hyperphor.way.feeds
   [hyperphor.way.ui.config :as config]
   [re-frame.core :as rf]
   [hyperphor.multitool.browser :as browser]
   [hyperphor.nlflame.main :as main]
   [hyperphor.nlflame.pimento :as pimento]
   [hyperphor.way.web-utils :as wu]
   )) 

(defn header
  []
  [:div.header
   [:h1 "NLFlame ontology-based query tool"
    [:span.m-3 
     (when @(rf/subscribe [:loading?])
       (wu/spinner 1))]
    ]])

(defn about
  []
  [:div.p-3 {:style {:width "800px"}}
   [:p
    "NLFlame is a tool for building natural-language interfaces to graph databases."]
   [:p "A product of Hyperphor, sponsored by the Parker Institute for Cancer Immunotherapy"]
   [:p
    [:a {:href "https://github.hyperphor/nlflame"} "Source"]]
   ])

(defn schema
  []
  ;; Cute but autocomplete breaks out and does a full page nav
  [:iframe {:src "alzabo/index.html" :style {:width "100%" :height "100%"}}])

;;; TEMP replaces one in  way/ionit.cljs
;;; No aparently not loaded in time, put it in core
(rf/reg-event-db
 :initialize-db
 (fn [_ _]
   {:app (config/config :app-title)
    :route [:home]             ;TODO router not in Way yet, but Traverse uses this
    }))

(defn app-ui
  []
  [:div
   [modal/modal]
   [header]
   [flash/flash]
   [tabs/tabs-nav
    :tab
    (array-map
     :main main/ui
     :about about
     :schema schema
     :pimento pimento/ui
     )
    []]
   ])

;;; TODO back to → way
(defn way-init
  [app-ui inits]
  (reset! init/root-ui app-ui)
  (config/init
   #(let [path (browser/browser-pathname)]
      (rf/dispatch-sync [:initialize-db])
      ;; TODO this shoudl go away, handle in nav, but not quite working. See AARDVARK
      (rf/dispatch-sync [:set-path path])
      (when inits (inits))
      (init/mount-root)
      )))

(defn ^:export init
  []
  #_ (init/init app-ui nil)
  (way-init app-ui nil))





