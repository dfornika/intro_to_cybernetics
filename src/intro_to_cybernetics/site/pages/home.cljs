(ns intro-to-cybernetics.site.pages.home
  (:require [intro-to-cybernetics.site.routes :as routes]
            [intro-to-cybernetics.site.components.tufte :as tufte]))

(def ^:private parts
  [{:title "Part One: Mechanism"
    :chapters [[1 "What is New"]
               [2 "Change" :chapter-2]
               [3 "The Determinate Machine" :chapter-3]
               [4 "The Machine with Input" :chapter-4]
               [5 "Stability"]
               [6 "The Black Box"]]}
   {:title "Part Two: Variety"
    :chapters [[7 "Quantity of Variety"]
               [8 "Transmission of Variety"]
               [9 "Incessant Transmission"]
               [10 "Regulation in Biological Systems"]]}
   {:title "Part Three: Regulation and Control"
    :chapters [[11 "Requisite Variety"]
               [12 "The Error-Controlled Regulator"]
               [13 "Regulating the Very Large System"]
               [14 "Amplifying Regulation"]]}])

(defn page []
  [:article
   [:h1 "An Introduction to Cybernetics"]
   [:p.subtitle "A companion and study guide to W. Ross Ashby’s book of 1956"]
   [:section
    [:p
     [tufte/newthought "This is a working notebook"]
     " for reading Ashby slowly, a chapter at a time. Each page takes a few
      of the book’s examples and exercises and makes them runnable: change
      the numbers, step a machine along, and watch what the transformation
      does."
     [tufte/sidenote "sn-cljc"
      "The examples are plain Clojure in "
      [:code ".cljc"]
      " files, so the same functions run at the REPL and on this page."]]
    [:p "Ashby builds the whole subject on one idea: a "
     [:em "transformation"]
     " that takes each state to a next state. Machines, stability, black
      boxes, variety and regulation all grow out of applying transformations
      over and over, so the early chapters reward going slowly."]
    [:p "Read the book alongside. A "
     [:a {:href "https://pespmc1.vub.ac.be/ASHBBOOK.html"} "free copy"]
     " is online at Principia Cybernetica, with the permission of Ashby’s
      estate. These pages explain in their own words and cite sections like
      S.2/4, so they work best with the book open."]]
   [:section
    [:h2 "Contents"]
    (for [{:keys [title chapters]} parts]
      ^{:key title}
      [:div.contents-part
       [:p.contents-part-title title]
       [:ol.contents
        (for [[number chapter-title page-id] chapters]
          ^{:key number}
          [:li {:value number}
           (if page-id
             [:a {:href (routes/href page-id)} chapter-title]
             [:span.not-yet chapter-title])])]])
    [:p.small "Chapters in grey don’t have a page yet."]]])
