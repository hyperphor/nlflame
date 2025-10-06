(ns org.parkerici.okc.frontend.nlq
  (:require [re-frame.core :as rf]
            #_ [org.parkerici.okc.frontend.nlq-viz :as nlqv]
            [com.hyperphor.way.form :as form]
            [com.hyperphor.way.cards :as cards]
            #_ [org.parkerici.okc.nlq.examples :as examples]
            [com.hyperphor.way.aggrid :as ag]
            [com.hyperphor.way.web-utils :as wu]
            [com.hyperphor.way.api :as api]
            [com.hyperphor.way.markdown :as md]
            [clojure.pprint :as pprint]
            [clojure.string :as str]
            [org.candelbio.multitool.core :as u]
            [org.parkerici.okc.frontend.qbox :as qbox]
         )
  )

;;; ∩∪⊂ flatten hack ⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪

(defn walk-convert
  [f struct]
  (clojure.walk/postwalk (fn [x] (or (f x) x)) struct))

(defn flatten-key
  [k]
  (keyword (str (namespace k) "|" (name k))))

;;; No we only want toplevels
(defn flatten-keys
  [ds]
  (walk-convert
   (fn [x] (when (keyword? x) (flatten-key x)))
   ds))

(defn flattened-name
  [k]
  (second (re-find #"\|(.*)$" (name k))))

;;; ∩∪⊂ UI ⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪⊂⊃∩∪


;;; Hacky way to get informative columns at the front


(defn ds-cols
  [ds query]
  (let [query-keys (set (map flatten-key (u/walk-collect #(when (keyword? %) %) query)))
        counts (reduce (fn [acc row]
                         (reduce (fn [acc [k v]] (if v (update acc k (fnil inc 0)) acc)) acc row))
                       {} ds)
        ;; id first (TODO what about samples or others)
        counts (-> counts
                   (update :subject|id #(when % 1000))
                   (update :sample|id #(when % 1000)))
        ;; prioritize fields mentioned in query
        counts (reduce (fn [counts col] (if (contains? counts col)
                                          (update counts col #(+ 100 %))
                                          counts))
                       counts
                       query-keys)
        ]
    (map first (reverse (sort-by second counts)))))


(defn render-link
  [label url]
  (reagent.core/as-element 
   [:span.ag-cell-wrap-text   ;; .ag-cell-auto-height doesn't work, unfortunately.
    [:a.ent {:href url} label]]))



(defmulti display2 (fn [col row] col))

(defn display-value
  [v]
  (cond (string? v) v
        (:db|ident v) (flattened-name (:db|ident v))
        (vector? v)
        (flattened-name (:db|ident (first v))) ;TEMP, only works for timepoints
        :else (str v)))

(defmethod display2 :default
  [col row]
  (let [v (get row col)]
    (display-value v)))

(declare inspect-link)

(defmethod display2 :subject|id
  [col row]
  (render-link (get row col)
               (inspect-link :subject (:db|id row))))

;;; TODO yes this should be driven from schema.

(defmethod display2 :sample|id
  [col row]
  (render-link (get row col)
               (inspect-link :sample (:db|id row))))


(defmethod display2 :sample|subject
  [col row]
  (render-link (get-in row [col :subject|id])
               (inspect-link :subject (get-in row [col :db|id]))))


(defmethod display2 :transcript-measurement|sample
  [col row]
  (render-link (get-in row [col :sample|id])
               (inspect-link :sample (get-in row [col :db|id]))))

(defn grid-view
  [results query]
  [ag/ag-table 
   results
   :columns (ds-cols results query)
   :autosize? true
   :ag-grid-options
   {
    :defaultColDef
    {
     ;; No effect at all?
     ;; :valueFormatter (fn [v] (str "foo " v ))
     ;; I think this doesn't get called on boolean values????
     :cellRenderer (fn [x]
                     (let [v (-> (.-value x)
                                 (js->clj :keywordize-keys true))
                           col (keyword (.-field (.-colDef (.-column x))))
                           row (js->clj (.-data x) :keywordize-keys true)

                           ]

                       (display2 col row)))
     }
    }
   ])

;;; TODO the edited? machinery doesn't work to obscure React focus issue, so the button is always on
(defn datalog-pane
  [query edited?]
  [:div
   #_
   [:button.btn.float-end
    {:class (when edited? "btn-secondary") ;really should be disabled/enabled
     :on-click #(rf/dispatch [:nl-requery])}
    "Resubmit"]
   ;; Query
   (when query
     (if false #_ edit-mode
         (form/form-field {:type :textarea
                           :path [:qgen :datalog]
                           :style {:width "100%"
                                   :height "300px"
                                   :font-family "Monospace"}
                           })
         [:pre.m-3
          (with-out-str (pprint/pprint query))]))])

(defn ^:export inspect
  [type id]
  (rf/dispatch [:inspect (keyword type) id]))

;;; Surely there's a cleaner way to do this?
(defn inspect-link
  [type id]
  (u/expand-template "javascript:org.parkerici.okc.frontend.nlq.inspect('{{type}}','{{id}}');"
                     {:type (name type) :id id}
                     :allow-missing? true ;TEMP
                     ))

(rf/reg-event-db
 :inspect
 (fn [db [_ type id]]
   (rf/dispatch [:open-card :nlq :inspector])
   (assoc db :inspect {:type type :dbid id})))

(rf/reg-sub
 :inspect
 (fn [db _]
   (:inspect db)))

;;; TODO should be ontology driven
(defn object-id
  [type object]
  (case type
    :subject (:subject|id object)
    :sample (:sample|id object)))

(defn inspect-pane
  []
  (let [{:keys [dbid type]} @(rf/subscribe [:inspect])
        object (when dbid (flatten-keys @(rf/subscribe [:data :inspect {:dbid dbid}])))
        ;; TEMP Remove false values just to keep subjects a reasonable size
        object (u/dissoc-if #(= (second %) false) object)
        id (and object (object-id type object))
        ]
    (if object
      ;; TODO might want a mode or view that does this
      #_ [:pre (with-out-str (pprint/pprint object))]
      [:div
       [:h3.inspect-head.alert.alert-primary type " " id]
       [:table.table.table-sm.obj
        [:tbody
         (for [[att value] (sort-by first object)]
           [:tr
            [:th.align-top (name att)]
            [:td (display2 att object)]])]]]
      "Click on an object ref")))

(defn viz-query
  []
  [qbox/ui :vizq
           {:examples examples/viz-examples
            ;; TODO more needed!
            :button-label "Visualize"}
   ])

;;; TODO stretch, add semantic columns aka Groups
;;; TODO this is really reinventing Enflame without the blocks, why not just reuse it wholesale?


(defn query-card
  []
  [qbox/ui
   :qgen {:button-label "Query"
          :examples examples/examples}])

(defn ui
  []
  (let [{:keys [results query text error]} @(rf/subscribe [:qbox-response :qgen])
        results #_ (map #(dissoc % :db/id) results) ; ;; Don't want to show this, but may want to retain for UI
        (flatten-keys results)
        edited? false #_ (not (= query (cljs.reader/read-string @(rf/subscribe [:form-field-value [:qgen :datalog]]))))        
        ]  
    (prn :q query)
    
    [:div.hstack.istack.m-3.gap-3
     {:style {:height "90%"}}
     ;; LH col
     [:div {:style {:max-width "600px" :min-width "600px"}}
      [cards/cards
       :nlq
       [{:name :query
         :view query-card
         }
        {:name :plan
         :view (fn []
                 ;; Text
                 (when text [:div.m-3 (md/render text)]))
         }
        {:name :datalog
         :view (fn [] (datalog-pane query edited?))
         }
        (when error
          {:name :error
           :open? true
           :view (fn [] [:div.alert.alert-warning [:pre {:style {:text-wrap "auto"}} error]])})
        {:name :inspector
         :view inspect-pane}
        {:name :visualize
         :view viz-query}
        ]]
      ]

     ;; Table

     ;; TODO it would be really nice if ag-grid could work on real cljs objects...
     [:div.vstack {:style {:min-width "300px"}}
      [:div {:style {:height "50%" :min-width "800px"}}
       [grid-view results query]]
      [:div
       (when-not (empty? results)
         [nlqv/ui results])]]
     ]))  


;;; TODO a separate generative worflow for visualization.
