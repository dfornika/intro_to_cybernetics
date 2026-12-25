(ns intro-to-cybernetics.site.db
  "The shape of re-frame's app-db: the single map that holds all of the
  site's state. Everything on screen is derived from it by subscriptions
  (subs.cljs), and only event handlers (events.cljs) change it.")

(def default-db
  {:page :home

   ;; Chapter 2: the reader's own transformations.
   ;;   :t        the transformation on A..E in the workbench (a value of
   ;;             :X means "somewhere that isn't an operand")
   ;;   :power    which power of it to show
   ;;   :start    where the representative point starts on the graph
   ;;   :code     the letter-shift code: text typed and how far to shift
   ;;   :linear   n' = a·n + b, as typed, and which power to eliminate to
   ;;   :product  two transformations on a, b, c, to multiply both ways
   :chapter-2 {:t       {:A :D, :B :A, :C :E, :D :D, :E :D}
               :power   1
               :start   :B
               :code    {:text "HAL" :shift 1}
               :linear  {:a "2" :b "-3" :k 2}
               :product {:t {:a :b, :b :c, :c :c}
                         :u {:a :a, :b :a, :c :b}}}

   ;; Chapter 3: which exercise is open, and anything the reader has typed.
   ;; :inputs holds, per exercise id, {:texts ["30" "34"] :steps 5}. An
   ;; exercise with no entry shows its defaults from chapter-03/exercises.
   ;; :swing is the toy pendulum of S.3/11: where it's let go from, and
   ;; whether the record keeps its velocity as well as its angle.
   :chapter-3 {:selected :ex-08
               :inputs   {}
               :swing    {:angle 3 :velocity? false}}

   ;; Chapter 4.
   ;;   :switch   R on its own, driven by hand: where it started, how the
   ;;             switch is set now, and the parameter values used at each
   ;;             step so far (S.4/1)
   ;;   :z        the coupling, from P's states to R's parameter; starts
   ;;             as Ashby's Z (S.4/7)
   ;;   :history  the states of the whole machine the reader has stepped
   ;;             through
   :chapter-4 {:switch  {:start :c :alpha 1 :inputs []}
               :z       {:i 2, :j 3, :k 2}
               :history [[:a :j]]}})
