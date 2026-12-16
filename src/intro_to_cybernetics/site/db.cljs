(ns intro-to-cybernetics.site.db
  "The shape of re-frame's app-db: the single map that holds all of the
  site's state. Everything on screen is derived from it by subscriptions
  (subs.cljs), and only event handlers (events.cljs) change it.")

(def default-db
  {:page :home

   ;; Chapter 3: which exercise is open, and anything the reader has typed.
   ;; :inputs holds, per exercise id, {:texts ["30" "34"] :steps 5}. An
   ;; exercise with no entry shows its defaults from chapter-03/exercises.
   :chapter-3 {:selected :ex-08
               :inputs   {}}

   ;; Chapter 4: the coupled machine the reader is stepping through.
   :chapter-4 {:history [[:a :j]]}})
