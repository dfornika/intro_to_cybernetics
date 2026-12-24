(ns intro-to-cybernetics.site.pages.chapter-4
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.chapter-04 :as c4]
            [intro-to-cybernetics.site.events :as events]
            [intro-to-cybernetics.site.subs :as subs]
            [intro-to-cybernetics.site.format :as fmt]
            [intro-to-cybernetics.site.components.math :as math]
            [intro-to-cybernetics.site.components.tufte :as tufte]
            [intro-to-cybernetics.site.components.diagrams :as diagrams]
            [intro-to-cybernetics.site.components.lesson :as lesson]))

;; ---------------------------------------------------------------------
;; Small pieces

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

(defn- r-table []
  [transformation-table
   {:caption  "R, with parameter α"
    :operands c4/r-states
    :rows     (for [alpha [1 2 3]] [(str "R_" alpha) (c4/r-transformations alpha)])}])

(defn- tables []
  (let [z @(rf/subscribe [::subs/machine-z])]
    [:div.tables
     [r-table]
     [transformation-table
      {:caption  "P"
       :operands c4/p-states
       :rows     [["P" c4/p-transformation]]}]
     [transformation-table
      {:caption  "Z, the coupling"
       :operands c4/p-states
       :rows     [["\\alpha" z]]}]]))

;; ---------------------------------------------------------------------
;; Try it: R on its own, with a switch (S.4/1, Ex. 1 to 4)

(defn- switch-record
  "The line of behaviour so far, with the transformation used on each
  arrow."
  [{:keys [states inputs]}]
  [:p.record
   [:span.control-name "so far: "]
   [math/tex (name (first states))]
   (for [[i [alpha state]] (map-indexed vector (map vector inputs (rest states)))]
     ^{:key i}
     [:<> " " [math/tex (str "\\xrightarrow{R_" alpha "} " (name state))]])])

(defn- switch-figure []
  (let [alpha @(rf/subscribe [::subs/switch-alpha])
        graph @(rf/subscribe [::subs/switch-graph])
        {:keys [state inputs] :as run} @(rf/subscribe [::subs/switch-run])]
    [:figure
     [tufte/marginnote "mn-switch"
      "The graph is R’s with the switch where it is now. Flip the switch and
       the arrows change, but the four states stay the same (Ex. 4/1/2).
       Click a state to start again there."]
     [:div.controls
      [:span.control-group
       [:span.control-name "switch"]
       (for [a [1 2 3]]
         ^{:key a}
         [:button {:class (when (= a alpha) "selected")
                   :on-click #(rf/dispatch [::events/switch-set-alpha a])}
          [math/tex (str "R_" a)]])]
      [:button {:on-click #(rf/dispatch [::events/switch-step])} "step"]
      [:button.quiet {:on-click #(rf/dispatch [::events/switch-start state])} "start again from here"]]
     [diagrams/kinematic-graph (assoc graph
                                      :id "r-alone"
                                      :label name
                                      :gap 16
                                      :active state
                                      :path-edges (:path-edges run)
                                      :on-select #(rf/dispatch [::events/switch-start %]))]
     [switch-record run]
     (when (<= events/max-switch-steps (count inputs))
       [:p.small "That’s as many steps as the record keeps. Start again to keep going."])]))

;; ---------------------------------------------------------------------
;; Try it: P drives R (S.4/7)

(defn- coupling-controls []
  (let [z @(rf/subscribe [::subs/machine-z])
        {:keys [ashby?]} @(rf/subscribe [::subs/machine-summary])]
    [:div.controls.transform-row
     [:span.control-name "the coupling"]
     (for [p c4/p-states]
       ^{:key p}
       [:label.component
        [math/tex (str "Z(" (name p) ") =")]
        [:select {:value (str (z p))
                  :on-change #(rf/dispatch [::events/machine-set-z p (js/parseInt (.. % -target -value))])}
         (for [a [1 2 3]] ^{:key a} [:option {:value (str a)} (str a)])]])
     (when-not ashby?
       [:button.quiet {:on-click #(rf/dispatch [::events/machine-reset-z])} "back to Ashby’s Z"])]))

(defn- basin-summary []
  (let [{:keys [basins longest-transient]} @(rf/subscribe [::subs/machine-summary])
        cycle-sizes (sort > (map (comp count :cycle) basins))]
    [:p.small
     (if (= 1 (count basins)) "One basin" (str (count basins) " basins"))
     (if (= 1 (count basins)) ", ending in a cycle of " ", ending in cycles of ")
     (apply str (interpose ", " cycle-sizes))
     " states. The longest transient passes through "
     longest-transient
     " states before one repeats (S.4/5)."]))

(defn- narrow-screen?
  "True on a phone-sized screen, where tufte.css drops the margin. Read
  when the figure is drawn, so turning the phone needs a redraw to show."
  []
  (.-matches (.matchMedia js/window "(max-width: 760px)")))

(defn- machine-figure []
  (let [z @(rf/subscribe [::subs/machine-z])
        ;; Twelve states two basins wide shrink to unreadable labels on a
        ;; phone, so stack the basins there instead.
        graph @(rf/subscribe [::subs/machine-graph (if (narrow-screen?) 1 2)])
        history @(rf/subscribe [::subs/machine-history])
        state @(rf/subscribe [::subs/machine-state])
        path-edges @(rf/subscribe [::subs/machine-path-edges])]
    [:figure
     [tufte/marginnote "mn-machine"
      "Click any state to start there, then step. Change the coupling and
       the whole machine is redrawn. "
      [:span.path (interpose " → " (map fmt/machine-state history))]]
     [coupling-controls]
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
       [math/tex (str "R_" (z (second state)))]]]
     [basin-summary]]))

;; ---------------------------------------------------------------------
;; For the study group

(def ^:private questions
  [{:q "Ex. 4/1/3: start R at c, take two steps with the switch at R₁, then
        two more at R₂. Where does it end up? Work it out from the table
        first, then check with the switch above."
    :a "At b. Under R₁, c goes to d and d goes to b. Under R₂, b goes to a
        and a comes straight back to b."}
   {:q "Look down the c column of R’s table. What does it tell you about the
        parameter when R happens to be at c?"
    :a "All three transformations send c to d, so at c the setting of the
        switch makes no difference for that step. A parameter can be there
        and still have no effect, at least in some states, which is what
        Ex. 4/1/6 asks you to show. It is also why no inputs can take R from
        c to a in fewer than three steps (Ex. 4/1/4): the first step is
        always to d."}
   {:q "In n′ = n + a², with a and n positive whole numbers, which letter
        is the parameter? Is there a value of a that moves n up in steps of
        4, and one that holds n still? (After Ex. 4/2/3.)"
    :a "a is the parameter, since it appears only on the right (S.4/2).
        a = 2 moves n up by 4 at every step. No positive a holds n still,
        because a² is at least 1; only a = 0 would, and that isn’t allowed
        here."}
   {:q "Ex. 4/7/4: does the behaviour of the whole machine depend on how P
        and R are coupled?"
    :a "Yes. With Ashby’s Z, R ends up running as R₂ for good and every
        basin is a 2-cycle. Set Z(k) to 1 above and R alternates between R₂
        and R₁: the four basins become two, and one of them has a cycle of
        four states. The same two machines, joined differently, make a
        different whole."}
   {:q "In S.4/7, nothing R does gets back to P. What would have to change
        before R could affect P as well?"
    :a "P would need an input of its own: a parameter that picks one of
        several transformations, as R’s α does. Then a second coupling,
        from R’s state to P’s parameter, closes the loop. That is feedback,
        and S.4/8 builds an example of it from two machines that each have
        a parameter."}])

;; ---------------------------------------------------------------------
;; The page

(defn page []
  [:article
   [:h1 "The Machine with Input"]
   [:p.subtitle "Chapter 4: parameters, inputs, and joining one machine to another"]
   [:section
    [:p
     [tufte/newthought "Until now a machine had one transformation."]
     " Left to itself it just runs. Most real machines also have something
      that can be set from outside, like a switch, a dial or a valve, and
      each setting makes the machine behave differently. Ashby treats each
      setting as giving a different transformation on the same states, and
      calls whatever chooses among them the machine’s "
     [:em "parameter"]
     " (S.4/1)."
     [tufte/sidenote "sn-reading"
      "Read alongside sections 4/1 to 4/8. A free copy of the book is "
      [:a {:href lesson/free-copy} "online at Principia Cybernetica"]
      ", with the permission of Ashby’s estate. This page explains in its own
       words and cites sections like S.4/7."]]
    [:p "Two kinds of change now need keeping apart. A change of state is the
         machine working. A change of transformation is something done to the
         machine from outside. A machine described this way, as a set of
         closed, single-valued transformations with a parameter to choose
         among them, is a "
     [:em "transducer"]
     ", or machine with input, and the parameter is its input."]
    [:p "In equations the two roles are easy to tell apart (S.4/2). A
         variable that changes gets a prime on the left. A letter that only
         turns up on the right is a parameter: it needs a value before you
         can work out the next state. In"]
    [math/display "n' = n + a"]
    [:p [math/tex "n"]
     " is the operand and "
     [math/tex "a"]
     " the parameter, so this one line stands for a whole family of
      transformations, one for each value of "
     [math/tex "a"]
     ". With several parameters every combination of values gives a
      transformation, though different combinations can turn out to give the
      same one (S.4/3)."]
    [:p "Ashby then ties this to experiment (S.4/4): the parameters are the
         places where we can act on a system, and the variables we watch are
         its output. Hold the input fixed and the machine moves through a "
     [:em "transient"]
     " before it starts repeating itself (S.4/5)."
     [tufte/sidenote "sn-transient"
      "Ashby counts every state up to the first repeat, so a machine with "
      [math/tex "N"]
      " states can’t have a transient longer than "
      [math/tex "N"]
      "."]]]
   [:section
    [:h2 "Try it: turn the switch"]
    [:p
     [tufte/newthought "Here is Ashby’s R"]
     ", a machine on the four states "
     [math/tex "a, b, c, d"]
     " with three settings. Choose a setting, step, change the setting, step
      again. Each arrow in the record says which transformation made that
      move."]
    [:div.tables [r-table]]
    [switch-figure]
    [:p "This is what an input gives you: you can’t move R anywhere you like,
         only along the arrows of whichever transformation you choose. Try to
         bring it from "
     [math/tex "c"]
     " or "
     [math/tex "d"]
     " to "
     [math/tex "a"]
     " (Ex. 4/1/4)."]]
   [:section
    [:h2 "Joining two machines"]
    [:p
     [tufte/newthought "Machines can be joined"]
     " into a bigger machine, and the join has to respect each part (S.4/6).
      We don’t reach inside and rewire them. Instead one machine’s state sets
      the other’s parameter, so a coupling always runs from an output to an
      input."]
    [:p "In S.4/7, P is an ordinary machine on "
     [math/tex "i, j, k"]
     " with no input of its own. Its state sets R’s parameter through the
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
      " instead of " [math/tex "(d, i)"] ". It is fixed now."]
     " Ashby traces "
     [math/tex "(a, i) \\to (b, k) \\to (a, i)"]
     " and leaves the rest of the twelve states to the reader (Ex. 4/7/1
      and 2)."]]
   [:section
    [:h2 "Try it: all twelve states"]
    [machine-figure]
    [:p
     [tufte/newthought "With Ashby’s Z, four basins, every one a 2-cycle."]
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
    [:p "Now change the coupling and watch the basins. The two machines are
         the same every time; only the join differs (Ex. 4/7/4)."]]
   [:section
    [:h2 "Feedback"]
    [:p
     [tufte/newthought "Here the influence runs one way."]
     " When both machines have a parameter, each can be coupled to drive the
      other, and the action goes round in a circle. That circle is what
      Ashby calls feedback (S.4/8), and the book works an example of it with
      two small machines that you can trace by hand."]
    [:p "The rest of the chapter asks how to tell which parts of a whole
         affect which, and what changes when a system has more parts than we
         can follow one by one."]]
   [lesson/study-questions questions]])
