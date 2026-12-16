(ns intro-to-cybernetics.site.components.math
  "Typeset math with KaTeX."
  (:require ["katex" :as katex-module]))

;; KaTeX may arrive as the API itself or wrapped as an ES module default.
(def ^:private katex
  (or (.-default ^js katex-module) katex-module))

(defn- katex-element
  "An empty element that KaTeX draws into once React has put it on the
  page. (KaTeX writes into the DOM node directly; React leaves the
  element's insides alone because it never gave it any children.)"
  [tag tex display?]
  [tag {:ref (fn [el]
               (when el
                 (.render ^js katex tex el #js {:displayMode  display?
                                                :throwOnError false}))
               ;; React 19 treats a function returned from a ref callback
               ;; as its clean-up, so return nothing.
               nil)}])

(defn tex
  "Inline math: [tex \"x^2\"]"
  [s]
  [katex-element :span.math s false])

(defn display
  "Displayed (centred, block) math."
  [s]
  [katex-element :div.math-display s true])

(defn text
  "Plain text with $...$ for inline math: [text \"so $x' = 2x$ here\"]"
  [s]
  (into [:<>]
        (for [part (re-seq #"\$[^$]+\$|[^$]+" s)]
          (if (and (> (count part) 1) (= "$" (first part) (last part)))
            [tex (subs part 1 (dec (count part)))]
            part))))
