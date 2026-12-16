(ns intro-to-cybernetics.site.core
  "Start-up: set up app-db, follow the URL hash, and draw the app."
  (:require [reagent.dom.client :as rdc]
            [re-frame.core :as rf]
            [intro-to-cybernetics.site.events :as events]
            [intro-to-cybernetics.site.routes :as routes]
            ;; required for its side effect: registering the subscriptions
            [intro-to-cybernetics.site.subs]
            [intro-to-cybernetics.site.views :as views]))

(defonce ^:private root
  (delay (rdc/create-root (.getElementById js/document "app"))))

(defn- current-page []
  (routes/hash->page (.-hash js/location)))

(defn ^:dev/after-load mount!
  "Draws the app. shadow-cljs calls this again after every hot reload."
  []
  (rf/clear-subscription-cache!)
  (rdc/render @root [views/app]))

(defn init
  "Called once, when the page loads."
  []
  (rf/dispatch-sync [::events/initialize-db])
  (rf/dispatch-sync [::events/navigate (current-page)])
  (.addEventListener js/window "hashchange"
                     #(rf/dispatch [::events/navigate (current-page)]))
  (mount!))
