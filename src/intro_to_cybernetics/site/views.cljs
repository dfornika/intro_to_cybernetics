(ns intro-to-cybernetics.site.views
  (:require [re-frame.core :as rf]
            [intro-to-cybernetics.site.routes :as routes]
            [intro-to-cybernetics.site.subs :as subs]
            [intro-to-cybernetics.site.pages.home :as home]
            [intro-to-cybernetics.site.pages.chapter-2 :as chapter-2]
            [intro-to-cybernetics.site.pages.chapter-3 :as chapter-3]
            [intro-to-cybernetics.site.pages.chapter-4 :as chapter-4]))

(defn- nav [current]
  [:nav.site-nav
   (for [{:keys [id nav]} routes/pages]
     ^{:key id}
     [:a {:href (routes/href id)
          :class (when (= id current) "current")}
      nav])])

(defn app []
  (let [page @(rf/subscribe [::subs/page])]
    [:<>
     [nav page]
     (case page
       :chapter-2 [chapter-2/page]
       :chapter-3 [chapter-3/page]
       :chapter-4 [chapter-4/page]
       [home/page])
     [:footer.site-footer
      [:p "A study notebook for W. Ross Ashby, "
       [:em "An Introduction to Cybernetics"]
       " (Chapman & Hall, 1956). Source on "
       [:a {:href "https://github.com/dfornika/intro_to_cybernetics"} "GitHub"]
       "."]]]))
