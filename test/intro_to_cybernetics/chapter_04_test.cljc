(ns intro-to-cybernetics.chapter-04-test
  (:require [clojure.test :refer [deftest is testing]]
            [intro-to-cybernetics.core :as core]
            [intro-to-cybernetics.chapter-04 :as c4]))

(deftest coupled-machine-test
  (testing "the transitions Ashby gives in S.4/7"
    (is (= [:b :k] (c4/transducer-Q [:a :i])))
    (is (= [:a :i] (c4/transducer-Q [:b :k])))
    (is (= [:d :i] (c4/transducer-Q [:a :j])))))

(deftest whole-machine-test
  (is (= 12 (count c4/whole-machine-states)))
  (is (core/closed? c4/transducer-Q c4/whole-machine-states))
  (testing "four basins, each ending in a cycle of two states"
    (let [basins (core/basins c4/kinematic-graph)]
      (is (= 4 (count basins)))
      (is (every? #(= 2 (count (:cycle %))) basins))
      (is (= 12 (reduce + (map (comp count :states) basins)))))))
