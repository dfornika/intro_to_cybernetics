(ns intro-to-cybernetics.site.pages.chapter-2
  (:require [clojure.string :as str]
            [re-frame.core :as rf]
            [intro-to-cybernetics.chapter-02 :as c2]
            [intro-to-cybernetics.site.events :as events]
            [intro-to-cybernetics.site.subs :as subs]
            [intro-to-cybernetics.site.components.math :as math]
            [intro-to-cybernetics.site.components.tufte :as tufte]
            [intro-to-cybernetics.site.components.diagrams :as diagrams]))

(def free-copy
  "The free online copy, hosted by Principia Cybernetica with the
  permission of Ashby's estate."
  "https://pespmc1.vub.ac.be/ASHBBOOK.html")

(def ^:private workbench-operands [:A :B :C :D :E])

(def ^:private workbench-choices [:A :B :C :D :E :X])

;; ---------------------------------------------------------------------
;; Small pieces

(defn- two-row-tex
  "Ashby's way of writing a transformation: operands on top, transforms
  underneath, and an arrow to say which way it goes."
  [label t]
  (let [ops (c2/operands t)
        cells (fn [xs] (str/join " & " (map name xs)))]
    (str label "\\colon\\ \\downarrow\\begin{matrix}"
         (cells ops) "\\\\ " (cells (map t ops))
         "\\end{matrix}")))

(defn- transform-select [{:keys [value choices on-change]}]
  [:select {:value (name value)
            :on-change #(on-change (keyword (.. % -target -value)))}
   (for [c choices]
     ^{:key c} [:option {:value (name c)} (name c)])])

(defn- yes-no [label yes?]
  [:li [:span.control-name label] " "
   (if yes? [:span.yes "yes"] [:span.no "no"])])

;; ---------------------------------------------------------------------
;; The letter code (S.2/3, S.2/11)

(defn- letter-code []
  (let [{:keys [text shift]} @(rf/subscribe [::subs/c2-code])]
    [:figure
     [tufte/marginnote "mn-code"
      "Each shift is a power of the one-place shift. Twenty-six shifts bring
       every letter back to itself, so that power is the identity (S.2/9)."]
     [:div.controls
      [:label.control-group
       [:span.control-name "message"]
       [:input {:type "text" :size 14 :value text
                :on-change #(rf/dispatch [::events/c2-set-code :text (.. % -target -value)])}]]
      [:label.control-group
       [:span.control-name "shift"]
       [:input {:type "range" :min 0 :max 26 :value shift
                :on-change #(rf/dispatch [::events/c2-set-code :shift (js/parseInt (.. % -target -value))])}]
       [:span.readout shift]]]
     [:p.code-output (c2/encode shift text)]
     [math/display (str "\\text{Alpha}^{" shift "}\\colon\\ \\downarrow\\begin{matrix}"
                        "A & B & C & \\cdots & Y & Z\\\\ "
                        (str/join " & " (map #(c2/encode shift %) ["A" "B" "C"]))
                        " & \\cdots & "
                        (str/join " & " (map #(c2/encode shift %) ["Y" "Z"]))
                        "\\end{matrix}")]]))

;; ---------------------------------------------------------------------
;; The workbench (S.2/4 to S.2/12, S.2/17)

(defn- workbench-controls []
  (let [t @(rf/subscribe [::subs/c2-t])]
    [:div
     [:div.controls
      [:span.control-name "start from"]
      (for [[k label] [[:ashby "Ashby’s S.2/17"] [:identity "identity"] [:cycle "one cycle"]
                       [:two-cycles "two cycles"] [:unclosed "not closed"]]]
        ^{:key k}
        [:button {:on-click #(rf/dispatch [::events/c2-preset k])} label])]
     [:div.controls.transform-row
      [:span.control-name "or set each transform"]
      (for [o workbench-operands]
        ^{:key o}
        [:label.component
         [math/tex (str (name o) "\\to")]
         [transform-select {:value (t o)
                            :choices workbench-choices
                            :on-change #(rf/dispatch [::events/c2-set-transform o %])}]])]]))

(defn- matrix-table []
  (let [{:keys [columns rows]} @(rf/subscribe [::subs/c2-matrix])]
    [:table.transformation.matrix
     [:caption "as a matrix (S.2/10)"]
     [:thead
      [:tr [:th [math/tex "\\downarrow"]]
       (for [c columns] ^{:key c} [:th (name c)])]]
     [:tbody
      (for [[r cells] rows]
        ^{:key r}
        [:tr [:th (name r)]
         (for [[i on?] (map-indexed vector cells)]
           ^{:key i} [:td {:class (when on? "plus")} (if on? "+" "0")])])]]))

(defn- properties []
  (let [{:keys [closed? strays one-one? identity? period]} @(rf/subscribe [::subs/c2-properties])]
    [:div.properties
     [:p.caption "what kind it is"]
     [:ul
      (yes-no "closed (S.2/4)" closed?)
      (yes-no "one-one (S.2/8)" one-one?)
      (yes-no "identity (S.2/9)" identity?)]
     [:p.small
      (cond
        (not closed?) [:<> (str/join ", " (map name strays))
                       " isn’t an operand, so T can’t be applied a second time."]
        identity? "Nothing changes at all."
        period [:<> "One-one, so it only reshuffles: "
                [math/tex (str "T^{" period "}")] " is the identity."]
        :else "Many-one: two states merge, and nothing can tell them apart afterwards.")]]))

(defn- power-view []
  (let [n @(rf/subscribe [::subs/c2-power])
        powered @(rf/subscribe [::subs/c2-powered])]
    [:div
     [:div.controls
      [:label.control-group
       [:span.control-name "power"]
       [:input {:type "range" :min 0 :max 8 :value n
                :on-change #(rf/dispatch [::events/c2-set-power (js/parseInt (.. % -target -value))])}]
       [:span.readout n]]]
     (if powered
       [math/display (two-row-tex (str "T^{" n "}") powered)]
       [:p.small [math/tex (str "T^{" n "}")]
        " doesn’t exist: after one step the point is somewhere T says nothing
         about (S.2/12)."])]))

(defn- graph-view []
  (let [graph @(rf/subscribe [::subs/c2-graph])
        start @(rf/subscribe [::subs/c2-start])
        {:keys [states edges]} @(rf/subscribe [::subs/c2-orbit])]
    (if graph
      [:figure
       [tufte/marginnote "mn-graph"
        "Click a state to put the representative point there. The red line is
         where it goes. "
        [:span.path (interpose " → " (map name states))]]
       [diagrams/kinematic-graph (assoc graph
                                        :id "chapter-2-graph"
                                        :label name
                                        :gap 18
                                        :active start
                                        :path-edges edges
                                        :on-select #(rf/dispatch [::events/c2-start %]))]]
      [:p.small "No kinematic graph: it only makes sense once T is closed."])))

(defn- workbench []
  (let [t @(rf/subscribe [::subs/c2-t])]
    [:<>
     [workbench-controls]
     [math/display (two-row-tex "T" t)]
     [:div.tables
      [matrix-table]
      [properties]]]))

;; ---------------------------------------------------------------------
;; Elimination (S.2/13, S.2/14)

(defn- signed
  "\"+ 3\" or \"- 3\", for writing a·n + b."
  [b]
  (cond (zero? b) "" (neg? b) (str " - " (- b)) :else (str " + " b)))

(defn- rule-tex
  "lhs = a·var + b, written the way a person would, with the = aligned."
  [lhs a var b]
  (str lhs " &= " (case a 1 "" -1 "-" (str a)) var (signed b)))

(defn- elimination []
  (let [inputs @(rf/subscribe [::subs/c2-linear-inputs])
        {:keys [a b k power check]} @(rf/subscribe [::subs/c2-linear])
        [ak bk] power]
    [:figure
     [:div.controls
      [:span.control-group
       [:span.control-name "rule"]
       [math/tex "n' ="]
       [:input {:type "text" :input-mode "numeric" :size 3 :value (:a inputs)
                :on-change #(rf/dispatch [::events/c2-set-linear :a (.. % -target -value)])}]
       [math/tex "n\\ +"]
       [:input {:type "text" :input-mode "numeric" :size 3 :value (:b inputs)
                :on-change #(rf/dispatch [::events/c2-set-linear :b (.. % -target -value)])}]]
      [:label.control-group
       [:span.control-name "power"]
       [:input {:type "range" :min 1 :max 8 :value k
                :on-change #(rf/dispatch [::events/c2-set-linear :k (js/parseInt (.. % -target -value))])}]
       [:span.readout k]]]
     [math/display (str "\\begin{aligned}"
                        (rule-tex "T\\colon\\ n'" a "n" b)
                        "\\\\ "
                        (rule-tex (str "T^{" k "}\\colon\\ m'") ak "m" bk)
                        "\\end{aligned}")]
     [:p.small "Check, starting at 5: applying T " k (if (= k 1) " time" " times") " goes "
      (str/join " → " check)
      ", and the eliminated rule gives " (+ (* ak 5) bk) " in one go."]]))

;; ---------------------------------------------------------------------
;; Products (S.2/16)

(defn- small-table [label t]
  [:table.transformation
   [:caption [math/tex label]]
   [:thead [:tr (for [o (c2/operands t)] ^{:key o} [:th (name o)])]]
   [:tbody [:tr (for [o (c2/operands t)] ^{:key o} [:td (name (t o))])]]])

(defn- editable-table [label which t]
  [:table.transformation
   [:caption [math/tex label]]
   [:thead [:tr (for [o (c2/operands t)] ^{:key o} [:th (name o)])]]
   [:tbody
    [:tr (for [o (c2/operands t)]
           ^{:key o}
           [:td [transform-select {:value (t o)
                                   :choices [:a :b :c]
                                   :on-change #(rf/dispatch [::events/c2-set-product which o %])}]])]]])

(defn- products []
  (let [{:keys [t u ut tu]} @(rf/subscribe [::subs/c2-products])]
    [:figure
     [:div.tables
      [editable-table "T" :t t]
      [editable-table "U" :u u]]
     [:div.tables
      [small-table "UT\\ (T\\text{ first})" ut]
      [small-table "TU\\ (U\\text{ first})" tu]]
     [:p.small (if (= ut tu)
                 "These two happen to commute: the order makes no difference."
                 "UT and TU differ, so the order matters.")]]))

;; ---------------------------------------------------------------------
;; Questions

(def ^:private questions
  [{:q "Adding one to a digit, 0 to 9, isn’t closed. Why not, and what is
        the smallest change that makes it closed?"
    :a "9 goes to 10, which isn’t a digit. Sending 9 to 0 instead closes it,
        and turns it into a single cycle of length ten, like the letter
        code."}
   {:q "How many closed transformations are there on three operands? How
        many of those are one-one?"
    :a "Each of the three operands can go to any of the three, so 3 × 3 × 3
        = 27. The one-one ones are the rearrangements, 3 × 2 × 1 = 6. With
        n operands it is nⁿ against n!, so one-one transformations get rarer
        quickly."}
   {:q "In the workbench, can a many-one transformation ever have a power
        that is the identity? Try a few, then say why."
    :a "No. Once two states have gone to the same place, every later power
        keeps them together, and the identity keeps everything apart. A
        many-one step throws away the knowledge of where you came from,
        which is worth remembering for Part Two."}
   {:q "Why must the representative point always end up at a state that
        goes to itself, or going round a cycle?"
    :a "There are only finitely many states, so sooner or later the point
        lands on one it has visited before. From there T sends it the same
        way it went last time, for ever."}
   {:q "Pick something from your own day that changes in steps (a traffic
        light, a to-do list, a sourdough starter). What are its operands, and
        is the transformation closed and single-valued?"
    :a "No single answer. The interesting part is what you had to leave out
        to make it a transformation at all."}])

(defn- study-questions []
  [:section
   [:h2 "For the study group"]
   [:p "Have a go before opening the answers. The best test of a section is
        explaining it back in your own words."]
   (for [[i {:keys [q a]}] (map-indexed vector questions)]
     ^{:key i}
     [:div.question
      [:p [:span.question-number (str (inc i) ". ")] q]
      [:details [:summary "One way to see it"] [:p a]]])])

;; ---------------------------------------------------------------------
;; The page

(defn page []
  [:article
   [:h1 "Change"]
   [:p.subtitle "Chapter 2: transformations, and what happens when you repeat them"]

   [:section
    [:p
     [tufte/newthought "Ashby starts with change"]
     " rather than with things. Something is in one state, then it is in
      another, and we watch it in discrete steps (S.2/1)."
     [tufte/sidenote "sn-reading"
      "Read alongside sections 2/1 to 2/17. A free copy of the book is "
      [:a {:href free-copy} "online at Principia Cybernetica"]
      ", with the permission of Ashby’s estate. This page explains in its own
       words and cites sections like S.2/4."]
     " His vocabulary for one step is worth learning early, because the rest
      of the book uses it constantly (S.2/2):"]
    [:ul
     [:li [:em "operand"] ": the thing that gets acted on;"]
     [:li [:em "operator"] ": what acts on it;"]
     [:li [:em "transform"] ": what the operand becomes;"]
     [:li [:em "transition"] ": the change from one to the other, written "
      [math/tex "A \\to B"] "."]]
    [:p "A "
     [:em "transformation"]
     " is a set of transitions, one for each operand (S.2/3). That’s all.
      Ashby’s favourite example is a simple letter code: every letter moves
      one place along the alphabet, and Z goes round to A."]]

   [:section
    [:h2 "Try it: the letter code"]
    [letter-code]
    [:p "The table under the message is Ashby’s notation: operands on top,
         transforms underneath. Doing the code twice is the same as shifting
         by two, which is the idea of a "
     [:em "power"] " (S.2/11)."]]

   [:section
    [:h2 "Try it: a transformation of your own"]
    [:p
     [tufte/newthought "Five operands, A to E."]
     " Choose where each one goes. X stands for anywhere that isn’t one of
      the five."]
    [workbench]
    [:p "A transformation is "
     [:em "closed"]
     " when every transform is also an operand, so nothing leaves the set
      (S.2/4). It is "
     [:em "one-one"]
     " when no two operands share a transform, and "
     [:em "many-one"]
     " otherwise (S.2/8). The "
     [:em "identity"]
     " leaves everything where it is (S.2/9)."
     [tufte/sidenote "sn-single"
      "Ashby only considers transformations that are "
      [:em "single-valued"]
      ": each operand has exactly one transform (S.2/7). A Clojure map is
       single-valued by construction, which is why the code uses one."]]]

   [:section
    [:h2 "Powers"]
    [:p "Apply T, then apply it again to the result: that is "
     [math/tex "T^2"]
     ". Powers only make sense for a closed transformation; an unclosed one
      jams after the first step, because it says nothing about where to go
      from X (S.2/11, S.2/12). Set the workbench to “not closed” to see it."]
    [power-view]
    [:p
     [tufte/newthought "Rules work too."]
     " When the operands are numbers, a transformation can be a rule like "
     [math/tex "n' = 2n - 3"]
     ". Write the second step as "
     [math/tex "n'' = 2n' - 3"]
     ", substitute for "
     [math/tex "n'"]
     ", and the intermediate value disappears (S.2/13, S.2/14). Change the
      numbers and the power:"]
    [elimination]]

   [:section
    [:h2 "Products"]
    [:p "Two different transformations can be applied one after the other.
         Ashby writes "
     [math/tex "UT"]
     " for "
     [:em "T first, then U"]
     ", the same order as function composition (S.2/16). The order
      matters, and the product may not exist at all if T sends something
      where U has nothing to say."
     [tufte/sidenote "sn-comp"
      "In Clojure, " [:code "(comp u t)"] " is UT: it applies " [:code "t"]
      " first."]]
    [products]]

   [:section
    [:h2 "Kinematic graphs"]
    [:p
     [tufte/newthought "Draw an arrow"]
     " from each operand to its transform and you get the "
     [:em "kinematic graph"]
     " (S.2/17). Put a counter, the "
     [:em "representative point"]
     ", on one state and let it follow the arrows. Ashby’s example is the
      workbench’s starting transformation: B goes to A, A to D, C to E, E to
      D, and D stays put."]
    [graph-view]
    [:p "Every point ends up either at a state that goes to itself or going
         round a cycle, and the states that end in the same place form a "
     [:em "basin"]
     ". Change the workbench above and the graph redraws: “two cycles” gives
      three separate basins."]]

   [study-questions]])
