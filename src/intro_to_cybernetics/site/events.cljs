(ns intro-to-cybernetics.site.events
  "Event handlers: the only place app-db changes.

  The flow in re-frame, in one breath:
    1. a view calls (rf/dispatch [::some-event arg])
    2. the handler registered here gets the current app-db and the event
       vector, and returns a *description* of what should change
       (a new :db, plus any other effects under :fx)
    3. re-frame applies those effects; subscriptions that depend on the
       changed part of app-db recompute, and the views using them redraw.

  Handlers are pure functions, which is what makes them easy to test and
  to replay."
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.site.db :as db]
            [intro-to-cybernetics.chapter-02 :as c2]
            [intro-to-cybernetics.chapter-03 :as c3]
            [intro-to-cybernetics.chapter-04 :as c4]))

;; ---------------------------------------------------------------------
;; Effects
;;
;; An effect handler does the side-effecting work that an event handler
;; only asks for. Keeping it out here keeps the event handlers pure.

(rf/reg-fx
 ::scroll-to-top
 (fn [_]
   (.scrollTo js/window 0 0)))

;; ---------------------------------------------------------------------
;; Start-up and navigation

(rf/reg-event-db
 ::initialize-db
 (fn [_ _]
   db/default-db))

;; reg-event-fx (rather than reg-event-db) because this event does more
;; than change app-db: it also asks for the ::scroll-to-top effect.
(rf/reg-event-fx
 ::navigate
 (fn [{:keys [db]} [_ page]]
   (if (= page (:page db))
     {}
     {:db (assoc db :page page)
      :fx [[::scroll-to-top]]})))

;; ---------------------------------------------------------------------
;; Chapter 2: transformations

(def chapter-2-presets
  "Starting points for the workbench, by name."
  {:ashby     c2/ex-2-17-U
   :identity  {:A :A, :B :B, :C :C, :D :D, :E :E}
   :cycle     {:A :B, :B :C, :C :D, :D :E, :E :A}
   :two-cycles {:A :B, :B :A, :C :D, :D :C, :E :E}
   :unclosed  {:A :B, :B :C, :C :D, :D :E, :E :X}})

(rf/reg-event-db
 ::c2-set-transform
 (fn [db [_ operand transform]]
   (assoc-in db [:chapter-2 :t operand] transform)))

(rf/reg-event-db
 ::c2-preset
 (fn [db [_ preset]]
   (assoc-in db [:chapter-2 :t] (chapter-2-presets preset))))

(rf/reg-event-db
 ::c2-set-power
 (fn [db [_ n]]
   (assoc-in db [:chapter-2 :power] n)))

(rf/reg-event-db
 ::c2-start
 (fn [db [_ state]]
   (assoc-in db [:chapter-2 :start] state)))

(rf/reg-event-db
 ::c2-set-code
 (fn [db [_ k v]]
   (assoc-in db [:chapter-2 :code k] v)))

(rf/reg-event-db
 ::c2-set-linear
 (fn [db [_ k v]]
   (assoc-in db [:chapter-2 :linear k] v)))

(rf/reg-event-db
 ::c2-set-product
 (fn [db [_ which operand transform]]
   (assoc-in db [:chapter-2 :product which operand] transform)))

;; ---------------------------------------------------------------------
;; Chapter 3: the vector exercises

(defn- default-inputs
  "What the inputs show before the reader has changed anything."
  [exercise-id]
  (let [{:keys [initial steps]} (c3/exercises-by-id exercise-id)]
    {:texts (mapv str initial)
     :steps steps}))

(defn- update-inputs
  "Applies `f` to an exercise's inputs, starting from its defaults."
  [db exercise-id f & args]
  (update-in db [:chapter-3 :inputs exercise-id]
             (fn [inputs]
               (apply f (or inputs (default-inputs exercise-id)) args))))

(rf/reg-event-db
 ::select-exercise
 (fn [db [_ exercise-id]]
   (assoc-in db [:chapter-3 :selected] exercise-id)))

;; The text boxes store exactly what was typed, so half-typed numbers like
;; "-" or "1." don't get rewritten under the reader's cursor. The
;; ::initial-state subscription does the parsing.
(rf/reg-event-db
 ::set-initial-text
 (fn [db [_ exercise-id index text]]
   (update-inputs db exercise-id assoc-in [:texts index] text)))

(rf/reg-event-db
 ::set-steps
 (fn [db [_ exercise-id steps]]
   (update-inputs db exercise-id assoc :steps steps)))

(rf/reg-event-db
 ::reset-exercise
 (fn [db [_ exercise-id]]
   (update-in db [:chapter-3 :inputs] dissoc exercise-id)))

(rf/reg-event-db
 ::set-swing
 (fn [db [_ k v]]
   (assoc-in db [:chapter-3 :swing k] v)))

;; ---------------------------------------------------------------------
;; Chapter 4: R on its own, with its switch (S.4/1)

(def max-switch-steps
  "How many steps the switch record keeps."
  30)

(rf/reg-event-db
 ::switch-start
 (fn [db [_ state]]
   (update-in db [:chapter-4 :switch] assoc :start state :inputs [])))

(rf/reg-event-db
 ::switch-set-alpha
 (fn [db [_ alpha]]
   (assoc-in db [:chapter-4 :switch :alpha] alpha)))

(rf/reg-event-db
 ::switch-step
 (fn [db _]
   (update-in db [:chapter-4 :switch]
              (fn [{:keys [alpha inputs] :as switch}]
                (if (< (count inputs) max-switch-steps)
                  (update switch :inputs conj alpha)
                  switch)))))

;; ---------------------------------------------------------------------
;; Chapter 4: stepping the coupled machine (S.4/7)

(rf/reg-event-db
 ::machine-start
 (fn [db [_ state]]
   (assoc-in db [:chapter-4 :history] [state])))

(rf/reg-event-db
 ::machine-step
 (fn [db _]
   (let [z (get-in db [:chapter-4 :z])]
     (update-in db [:chapter-4 :history]
                (fn [history]
                  (conj history (c4/coupled-step z (peek history))))))))

;; Changing the coupling makes a different machine, so the steps taken so
;; far no longer belong to it: start again from where the reader is now.
(defn- set-coupling [db z]
  (-> db
      (assoc-in [:chapter-4 :z] z)
      (update-in [:chapter-4 :history] (fn [history] [(peek history)]))))

(rf/reg-event-db
 ::machine-set-z
 (fn [db [_ p-state alpha]]
   (set-coupling db (assoc (get-in db [:chapter-4 :z]) p-state alpha))))

(rf/reg-event-db
 ::machine-reset-z
 (fn [db _]
   (set-coupling db c4/z-coupling)))
