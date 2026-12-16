(ns intro-to-cybernetics.test-runner
  "Runs the JVM tests: `clojure -M:test`."
  (:require [clojure.test :as t]
            intro-to-cybernetics.core-test
            intro-to-cybernetics.chapter-02-test
            intro-to-cybernetics.chapter-03-test
            intro-to-cybernetics.chapter-04-test
            intro-to-cybernetics.layout-test))

(defn -main [& _]
  (let [{:keys [fail error]} (t/run-all-tests #"intro-to-cybernetics\..*-test")]
    (shutdown-agents)
    (System/exit (if (zero? (+ fail error)) 0 1))))
