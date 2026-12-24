(ns intro-to-cybernetics.site.components.lesson
  "Pieces every chapter page shares, so each one works as a week's lesson.")

(def free-copy
  "The free online copy of the book, hosted by Principia Cybernetica with
  the permission of Ashby's estate."
  "https://pespmc1.vub.ac.be/ASHBBOOK.html")

(defn study-questions
  "The questions for the group, each with an answer folded away.
  `questions` is a seq of {:q \"...\" :a \"...\"}."
  [questions]
  [:section
   [:h2 "For the study group"]
   [:p "Have a go before opening the answers. The best test of a section is
        explaining it back in your own words."]
   (for [[i {:keys [q a]}] (map-indexed vector questions)]
     ^{:key i}
     [:div.question
      [:p [:span.question-number (str (inc i) ". ")] q]
      [:details [:summary "One way to see it"] [:p a]]])])
