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

;; ---------------------------------------------------------------------
;; Chapter 4: stepping the coupled machine

(rf/reg-event-db
 ::machine-start
 (fn [db [_ state]]
   (assoc-in db [:chapter-4 :history] [state])))

(rf/reg-event-db
 ::machine-step
 (fn [db _]
   (update-in db [:chapter-4 :history]
              (fn [history]
                (conj history (c4/transducer-Q (peek history)))))))
