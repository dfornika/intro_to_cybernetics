(ns intro-to-cybernetics.site.pages.chapter-3
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.chapter-03 :as c3]
            [intro-to-cybernetics.site.events :as events]
            [intro-to-cybernetics.site.subs :as subs]
            [intro-to-cybernetics.site.format :as fmt]
            [intro-to-cybernetics.site.components.math :as math]
            [intro-to-cybernetics.site.components.tufte :as tufte]
            [intro-to-cybernetics.site.components.diagrams :as diagrams]
            [intro-to-cybernetics.site.components.lesson :as lesson]))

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

(defn- swing-record []
  (let [{:keys [angle velocity?]} @(rf/subscribe [::subs/swing])
        {:keys [trajectory transitions single?]} @(rf/subscribe [::subs/swing-record])
        show (if velocity? fmt/vector-state fmt/number)
        view (if velocity? identity first)]
    [:figure
     [tufte/marginnote "mn-swing"
      "A toy of our own, not Ashby’s numbers: a pendulum on whole numbers
       that goes round in six steps. Each step is "
      [math/tex "x' = v,\\ v' = v - x"]
      ", where " [math/tex "x"] " is the angle and " [math/tex "v"]
      " the velocity."]
     [:div.controls
      [:label.control-group
       [:span.control-name "let go at angle"]
       [:input {:type "range" :min 1 :max 5 :value angle
                :on-change #(rf/dispatch [::events/set-swing :angle (js/parseInt (.. % -target -value))])}]
       [:span.readout angle]]
      [:label.control-group
       [:input {:type "checkbox" :checked velocity?
                :on-change #(rf/dispatch [::events/set-swing :velocity? (.. % -target -checked)])}]
       [:span.control-name "record the velocity too"]]]
     [diagrams/line-chart {:trajectory trajectory :labels ["angle" "velocity"]}]
     [:p.record [:span.control-name "the record: "]
      (interpose " → " (map (comp show view) trajectory))]
     [:table.numbers.transitions
      [:thead [:tr [:th "seen"] [:th "followed by"]]]
      [:tbody
       (for [[seen nexts] transitions]
         ^{:key (show seen)}
         [:tr {:class (when (< 1 (count nexts)) "conflict")}
          [:td (show seen)]
          [:td (interpose ", " (map show nexts))]])]]
     [:p.small
      (if single?
        "Every recorded state is always followed by the same one, so the
         record behaves like a closed, single-valued transformation: a
         determinate machine."
        "The same angle is followed by different angles, depending on which
         way the pendulum was swinging. Watched this way it isn’t a
         determinate machine at all.")]]))

(def ^:private questions
  [{:q "Pick one of Ashby’s examples from S.3/1, such as a wound clock or a
        culture of bacteria. What would you take as its state, and what
        counts as one step?"
    :a "No single answer. For the clock, the state might be the position of
        the hands, with a step of one minute. Choosing a different state or
        a different step gives a different machine, which is the point of
        S.3/11."}
   {:q "In Charles and David’s game, why must both new values be worked out
        from the old pair, and not one after the other?"
    :a "Ashby’s notation means every component changes at the same moment
        (S.3/6). If you update Charles first and then use his new value for
        David, you have quietly written a different transformation, and the
        numbers drift away from the book’s. The old scratchpad code made the
        same kind of slip in Chapter 4."}
   {:q "In the pendulum above, why does recording the velocity make the
        record single-valued? What else might a real pendulum need?"
    :a "At a given angle the pendulum can be on its way out or on its way
        back, and the angle alone can’t tell those apart; the velocity
        can. A real pendulum might also need its length, friction or the
        air, depending on how closely you look. Ashby’s point is that a
        system is a list of variables we choose, and a poor choice shows up
        as behaviour that isn’t single-valued."}
   {:q "Is it a problem that Ashby treats change in discrete steps when many
        real things change continuously?"
    :a "Not much (S.3/3). Small enough steps follow continuous change as
        closely as you like, and in practice we only ever observe at
        intervals anyway."}])

(defn page []
  [:article
   [:h1 "The Determinate Machine"]
   [:p.subtitle "Chapter 3: machines, states with several components, and what a system is"]
   [:section
    [:p
     [tufte/newthought "Ashby calls a machine determinate"]
     " when it behaves like a closed, single-valued transformation: from
      each state there is exactly one next state, and it is always another
      state of the same machine (S.3/1). Let it run and you get a sequence
      of states, its "
     [:em "line of behaviour"]
     " or trajectory."
     [tufte/sidenote "sn-reading"
      "Read alongside sections 3/1 to 3/11. A free copy of the book is "
      [:a {:href lesson/free-copy} "online at Principia Cybernetica"]
      ", with the permission of Ashby’s estate. This page explains in its own
       words and cites sections like S.3/5."]]
    [:p "His examples range from a wound clock to a culture of bacteria and a
         fish’s courtship. What they share isn’t what they are made of but
         how they behave, and behaviour is what the book studies. Closure
         matters because a machine can always be left to run a little
         longer (S.3/2), and every equilibrium, cycle or restart of the real
         machine shows up in the kinematic graph of its transformation
         (S.3/4)."]
    [:p "A state can have several components, written as a vector such as "
     [math/tex "[c, d]"]
     " (S.3/5). The transformation then has one rule per component (S.3/6),"
     [tufte/sidenote "sn-simultaneous"
      "This is the detail that trips people up when writing the code: compute
       every new component from the " [:em "old"] " vector, never from a
       component you have just updated."]
     " and all of them change at the same moment."]]
   [:section
    [:h2 "Try it: the exercises"]
    [:p "Pick an exercise, change the starting state or the number of steps,
         and the chart and table follow."]
    [exercise-picker]
    [exercise-view]]
   [:section
    [:h2 "Try it: what is a system?"]
    [:p
     [tufte/newthought "A real pendulum has endless properties"]
     ": its colour, its temperature, the length of its string. A "
     [:em "system"]
     " is the short list of variables we choose to watch (S.3/11). Choose
      badly and the behaviour stops being single-valued. Watch the angle
      alone, then tick the box to record the velocity too."]
    [swing-record]]
   [lesson/study-questions questions]])
