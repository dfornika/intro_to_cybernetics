(ns intro-to-cybernetics.site.pages.chapter-4
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.chapter-04 :as c4]
            [intro-to-cybernetics.site.events :as events]
            [intro-to-cybernetics.site.subs :as subs]
            [intro-to-cybernetics.site.format :as fmt]
            [intro-to-cybernetics.site.components.math :as math]
            [intro-to-cybernetics.site.components.tufte :as tufte]
            [intro-to-cybernetics.site.components.diagrams :as diagrams]))

(defn- transformation-table
  "A small table: one row per transformation, one column per operand."
  [{:keys [caption operands rows]}]
  [:table.transformation
   [:caption caption]
   [:thead
    [:tr [:th [math/tex "\\downarrow"]]
     (for [o operands] ^{:key o} [:th (name o)])]]
   [:tbody
    (for [[row-name mapping] rows]
      ^{:key row-name}
      [:tr [:th [math/tex row-name]]
       (for [o operands] ^{:key o} [:td (let [v (mapping o)] (if (keyword? v) (name v) v))])])]])

(defn- tables []
  [:div.tables
   [transformation-table
    {:caption  "R, with parameter α"
     :operands c4/r-states
     :rows     (for [alpha [1 2 3]] [(str "R_" alpha) (c4/r-transformations alpha)])}]
   [transformation-table
    {:caption  "P"
     :operands c4/p-states
     :rows     [["P" c4/p-transformation]]}]
   [transformation-table
    {:caption  "Z, the coupling"
     :operands c4/p-states
     :rows     [["\\alpha" c4/z-coupling]]}]])

(defn- machine-figure []
  (let [graph @(rf/subscribe [::subs/machine-graph])
        history @(rf/subscribe [::subs/machine-history])
        state @(rf/subscribe [::subs/machine-state])
        path-edges @(rf/subscribe [::subs/machine-path-edges])]
    [:figure
     [tufte/marginnote "mn-machine"
      "Click any state to start there, then step. "
      [:span.path (interpose " → " (map fmt/machine-state history))]]
     [diagrams/kinematic-graph (assoc graph
                                      :id "whole-machine"
                                      :label fmt/machine-state
                                      :gap 24
                                      :active state
                                      :path-edges path-edges
                                      :on-select #(rf/dispatch [::events/machine-start %]))]
     [:div.controls
      [:button {:on-click #(rf/dispatch [::events/machine-step])} "step"]
      [:button.quiet {:on-click #(rf/dispatch [::events/machine-start state])} "start again from here"]
      [:span.readout "now at " [math/tex (str "(" (name (first state)) ",\\, " (name (second state)) ")")]
       ", so R runs as "
       [math/tex (str "R_" (c4/z-coupling (second state)))]]]]))

(defn page []
  [:article
   [:h1 "The Machine with Input"]
   [:p.subtitle "Chapter 4: coupling one machine to another (S.4/7)"]
   [:section
    [:p
     [tufte/newthought "A machine with input"]
     " is a set of transformations, one for each value of a parameter. Here R
      works on the states "
     [math/tex "a, b, c, d"]
     ", and its parameter "
     [math/tex "\\alpha"]
     " picks which of three transformations is in force."]
    [:p "P is an ordinary determinate machine on "
     [math/tex "i, j, k"]
     ". To couple them, let P’s state set R’s parameter through the
      table Z. P now drives R, and nothing R does gets back to P."]
    [tables]
    [:p "The whole machine has a state "
     [math/tex "(r, p)"]
     " with twelve possible values, and one step is"]
    [math/display "(r,\\ p) \\;\\longmapsto\\; \\bigl(R_{Z(p)}(r),\\ P(p)\\bigr)"]
    [:p "Both parts move at the same moment, so R’s parameter is read from P’s
         state before the step."
     [tufte/sidenote "sn-scratchpad-bug"
      "The old scratchpad read it from P’s next state. That agrees with Ashby
       from " [math/tex "(a, i)"] " only because " [math/tex "Z(i) = Z(k)"]
      ", and sends " [math/tex "(a, j)"] " to " [math/tex "(b, i)"]
      " instead of the book’s " [math/tex "(d, i)"] ". It is fixed now."]
     " Ashby traces two of the lines of behaviour: "
     [math/tex "(a, i) \\to (b, k) \\to (a, i)"]
     " and "
     [math/tex "(a, j) \\to (d, i) \\to \\cdots"]
     "."]]
   [:section
    [:h2 "All twelve states"]
    [machine-figure]
    [:p
     [tufte/newthought "Four basins, every one a 2-cycle."]
     " That isn’t luck. P alone reaches its cycle "
     [math/tex "i \\leftrightarrow k"]
     " within one step, and "
     [math/tex "Z(i) = Z(k) = 2"]
     ", so from then on R always runs as "
     [math/tex "R_2"]
     ", which swaps "
     [math/tex "a \\leftrightarrow b"]
     " and "
     [math/tex "c \\leftrightarrow d"]
     ". Both parts settle into cycles of length two, in step."]
    [:p "Try changing Z in your head: if "
     [math/tex "Z(k)"]
     " were 1 instead, R would alternate between two different
      transformations. Which basins would survive?"]]])
