(ns intro-to-cybernetics.chapter-04-test
  (:require [clojure.test :refer [deftest is testing]]
            [intro-to-cybernetics.core :as core]
            [intro-to-cybernetics.chapter-04 :as c4]))

(deftest machine-with-input-test
  (testing "each value of the parameter gives a closed transformation on R's states"
    (doseq [alpha [1 2 3]]
      (is (core/closed? (c4/r-transformations alpha) c4/r-states))))
  (testing "Ex. 4/1/3: two steps under R1 from c, then two under R2"
    (is (= [:c :d :b :a :b] (c4/run-inputs :c [1 1 2 2]))))
  (testing "Ex. 4/1/4: the shortest inputs that bring R to a"
    (is (= [1 2] (c4/shortest-inputs :d :a)))
    (is (= [1 1 2] (c4/shortest-inputs :c :a)))
    (is (= [] (c4/shortest-inputs :a :a))))
  (testing "at c the parameter makes no difference: every R sends it to d"
    (is (= [:c] (c4/indifferent-states)))))

(deftest coupled-machine-test
  (testing "the transitions Ashby gives in S.4/7"
    (is (= [:b :k] (c4/transducer-Q [:a :i])))
    (is (= [:a :i] (c4/transducer-Q [:b :k])))
    (is (= [:d :i] (c4/transducer-Q [:a :j]))))
  (testing "coupled-step with Ashby's Z is the same machine"
    (doseq [state c4/whole-machine-states]
      (is (= (c4/transducer-Q state) (c4/coupled-step c4/z-coupling state))))))

(deftest whole-machine-test
  (is (= 12 (count c4/whole-machine-states)))
  (is (core/closed? c4/transducer-Q c4/whole-machine-states))
  (testing "Ex. 4/7/2: four basins, each ending in a cycle of two states"
    (let [basins (core/basins c4/kinematic-graph)]
      (is (= 4 (count basins)))
      (is (every? #(= 2 (count (:cycle %))) basins))
      (is (= 12 (reduce + (map (comp count :states) basins))))))
  (testing "S.4/5: from (a, j) the machine passes three states before one repeats"
    (is (= 3 (c4/transient-length c4/kinematic-graph [:a :j])))
    (is (= 2 (c4/transient-length c4/kinematic-graph [:a :i])))
    (is (= 3 (c4/longest-transient c4/kinematic-graph)))))

(deftest coupling-matters-test
  (testing "Ex. 4/7/4: with Z(k) = 1, R alternates R2 and R1, and the basins change"
    (let [graph (c4/whole-machine-graph {:i 2, :j 3, :k 1})
          basins (core/basins graph)]
      (is (core/closed? graph c4/whole-machine-states))
      (is (= 2 (count basins)))
      (is (= #{2 4} (set (map (comp count :cycle) basins))))
      (is (= 12 (reduce + (map (comp count :states) basins)))))))
