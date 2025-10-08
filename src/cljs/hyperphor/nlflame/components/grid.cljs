(ns hyperphor.nlflame.components.grid
  (:require [re-frame.core :as rf]
            [com.hyperphor.way.aggrid :as ag]
            #_ [com.hyperphor.way.draggable :as d]
            [hyperphor.nlflame.way.draggable :as d]
            ))

;;; TODO needs a way to expand


(defmulti display2 (fn [col row] col))

(defn flattened-name
  [k]
  (second (re-find #"\|(.*)$" (name k))))

#_
(defn display-value
  [v]
  (prn :dv v)
  (cond (string? v) v
        ;; (:db|ident v)  (flattened-name (:db|ident v))
        (:ident v) v
        (vector? v)
        (flattened-name (:ident (first v))) ;TEMP, only works for timepoints
        :else (str v)))

;;; TEMP for dev
(defn display-value
  [v]
  (str v))

(defmethod display2 :default
  [col row]
  (let [v (get row col)]
    (display-value v)))

(declare inspect-link)

(defn render-link
  [label url]
  (reagent.core/as-element 
   [:span.ag-cell-wrap-text   ;; .ag-cell-auto-height doesn't work, unfortunately.
    [:a.ent {:href url} label]]))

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
  [results]
  [ag/ag-table 
   results
   ;; TODO this can be read off a pin. 
   ;; :columns (ds-cols results query) ;;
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


(defn view
  [id & {:keys [] :as args}]
  (let [value @(rf/subscribe [:pin id :in])]
    [d/draggable-widget
     (merge
      {:id id
       :title "Data"
       :content
       (when value
         [:div {:style {:height "400px" :width "100%"}}
          [grid-view value]
          ]
         )
       :width "450px"
       :height "500px"}
      args)]))
