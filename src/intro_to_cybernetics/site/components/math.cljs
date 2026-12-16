(ns intro-to-cybernetics.site.components.math
  "Typeset math with KaTeX. It renders to an HTML string synchronously, so
  a Reagent component can just drop the result in."
  (:require ["katex" :as katex-module]))

;; KaTeX may arrive as the API itself or wrapped as an ES module default.
(def ^:private katex
  (or (.-default ^js katex-module) katex-module))

(defn- render [tex display?]
  (.renderToString ^js katex tex #js {:displayMode  display?
                                      :throwOnError false}))

(defn tex
  "Inline math: [tex \"x^2\"]"
  [s]
  [:span.math {:dangerouslySetInnerHTML {:__html (render s false)}}])

(defn display
  "Displayed (centred, block) math."
  [s]
  [:div.math-display {:dangerouslySetInnerHTML {:__html (render s true)}}])

(defn text
  "Plain text with $...$ for inline math: [text \"so $x' = 2x$ here\"]"
  [s]
  (into [:<>]
        (for [part (re-seq #"\$[^$]+\$|[^$]+" s)]
          (if (and (> (count part) 1) (= "$" (first part) (last part)))
            [tex (subs part 1 (dec (count part)))]
            part))))
