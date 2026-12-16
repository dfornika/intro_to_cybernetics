(ns intro-to-cybernetics.site.components.tufte
  "The bits of Tufte CSS that need particular markup. Sidenotes and margin
  notes sit in the margin on wide screens and fold behind a toggle on
  narrow ones; each needs an id that is unique on the page.")

(defn sidenote [id & content]
  [:<>
   [:label.margin-toggle.sidenote-number {:for id}]
   [:input.margin-toggle {:type "checkbox" :id id}]
   (into [:span.sidenote] content)])

(defn marginnote [id & content]
  [:<>
   [:label.margin-toggle {:for id} "⊕"]
   [:input.margin-toggle {:type "checkbox" :id id}]
   (into [:span.marginnote] content)])

(defn newthought [& content]
  (into [:span.newthought] content))
