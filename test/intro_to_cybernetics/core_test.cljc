(ns intro-to-cybernetics.core-test
  (:require [clojure.test :refer [deftest is testing]]
            [intro-to-cybernetics.core :as core]))

(deftest trajectory-test
  (is (= [1 2 4 8] (core/trajectory #(* 2 %) 1 3)))
  (is (= [5] (core/trajectory inc 5 0)))
  (testing "the old name still works"
    (is (= (core/trajectory inc 0 3) (core/recursive-transform inc 0 3)))))

(deftest kinematic-graph-test
  (let [t {:a :b, :b :c, :c :b}]
    (is (= t (core/kinematic-graph t [:a :b :c])))
    (is (core/closed? t [:a :b :c]))
    (is (not (core/closed? t [:a :b])))))

(deftest orbit-test
  (is (= {:transient [:a] :cycle [:b :c]}
         (core/orbit {:a :b, :b :c, :c :b} :a)))
  (is (= {:transient [] :cycle [:x]}
         (core/orbit {:x :x} :x))))

(deftest basins-test
  (let [graph {:a :b, :b :c, :c :b, :x :x, :y :x}]
    (is (= [{:cycle [:b :c] :states #{:a :b :c}}
            {:cycle [:x] :states #{:x :y}}]
           (core/basins graph)))))
