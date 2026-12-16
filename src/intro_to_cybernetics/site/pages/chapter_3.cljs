(ns intro-to-cybernetics.site.pages.chapter-3
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.chapter-03 :as c3]
            [intro-to-cybernetics.site.events :as events]
            [intro-to-cybernetics.site.subs :as subs]
            [intro-to-cybernetics.site.format :as fmt]
            [intro-to-cybernetics.site.components.math :as math]
            [intro-to-cybernetics.site.components.tufte :as tufte]
            [intro-to-cybernetics.site.components.diagrams :as diagrams]))

(defn- exercise-picker []
  (let [selected @(rf/subscribe [::subs/selected-exercise-id])]
    [:nav.exercise-picker
     (for [{:keys [id title]} c3/exercises]
       ^{:key id}
       [:button {:class (when (= id selected) "selected")
                 :on-click #(rf/dispatch [::events/select-exercise id])}
        title])]))

(defn- controls [{:keys [id symbols]}]
  (let [{:keys [texts steps]} @(rf/subscribe [::subs/exercise-inputs])]
    [:div.controls
     [:span.control-group
      [:span.control-name "start at"]
      (for [[i sym] (map-indexed vector symbols)]
        ^{:key i}
        [:label.component
         [math/tex (str sym "_0")]
         [:input {:type "text"
                  :input-mode "decimal"
                  :size 5
                  :value (nth texts i)
                  :on-change #(rf/dispatch [::events/set-initial-text id i (.. % -target -value)])}]])]
     [:label.control-group
      [:span.control-name "steps"]
      [:input {:type "range" :min 0 :max 40
               :value steps
               :on-change #(rf/dispatch [::events/set-steps id (js/parseInt (.. % -target -value))])}]
      [:span.readout steps]]
     [:button.quiet {:on-click #(rf/dispatch [::events/reset-exercise id])} "reset"]]))

(defn- trajectory-table [{:keys [symbols]} trajectory]
  [:details
   [:summary "The numbers"]
   [:table.numbers
    [:thead
     [:tr [:th "step"] (for [s symbols] ^{:key s} [:th [math/tex s]])]]
    [:tbody
     (for [[k state] (map-indexed vector trajectory)]
       ^{:key k}
       [:tr [:td k] (for [[c v] (map-indexed vector state)] ^{:key c} [:td (fmt/number v)])])]]])

(defn- exercise-view []
  (let [{:keys [id number title summary tex labels notes] :as exercise}
        @(rf/subscribe [::subs/exercise])
        trajectory @(rf/subscribe [::subs/trajectory])
        graph @(rf/subscribe [::subs/exercise-graph])]
    [:section.exercise
     [:h2 title]
     [:p
      [tufte/marginnote (str "mn-ex-" (name id)) "Exercise " number " of chapter 3."]
      summary]
     [math/display tex]
     [controls exercise]
     [:figure
      [tufte/marginnote (str "mn-chart-" (name id))
       "Each line is one component of the state, labelled at its last value."]
      [diagrams/line-chart {:trajectory trajectory :labels labels}]]
     (when graph
       [:figure
        [tufte/marginnote (str "mn-graph-" (name id))
         "The kinematic graph of every state this start can reach (Ex. 4)."]
        [diagrams/kinematic-graph (assoc graph
                                         :id (str "kg-" (name id))
                                         :label fmt/vector-state
                                         :gap 52)]])
     [trajectory-table exercise trajectory]
     (for [[i note] (map-indexed vector notes)]
       ^{:key i}
       [:p
        (when (zero? i) [tufte/newthought "What to notice. "])
        [math/text note]])]))

(defn page []
  [:article
   [:h1 "The Determinate Machine"]
   [:p.subtitle "Chapter 3: states with several components"]
   [:section
    [:p
     [tufte/newthought "Ashby calls a machine determinate"]
     " when it behaves like a closed, single-valued transformation: from
      each state there is exactly one next state, and it is always another
      state of the same machine. Run the transformation again and again and
      you get the machine’s line of behaviour, or trajectory."]
    [:p "A state can have several components, written as a vector such as "
     [math/tex "[c, d]"]
     ". The transformation then says how every component changes,"
     [tufte/sidenote "sn-simultaneous"
      "This is the detail that trips people up when writing the code: compute
       every new component from the " [:em "old"] " vector, never from a
       component you have just updated."]
     " and all of them change at the same moment."]
    [:p "Pick an exercise, change the starting state or the number of steps,
         and the chart and table follow."]]
   [:section
    [exercise-picker]
    [exercise-view]]])
