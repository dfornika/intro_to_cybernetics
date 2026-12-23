(ns intro-to-cybernetics.chapter-03-test
  (:require [clojure.test :refer [deftest is testing]]
            [intro-to-cybernetics.core :as core]
            [intro-to-cybernetics.chapter-03 :as c3]
            [intro-to-cybernetics.test-helpers :refer [same-numbers?]]))

(deftest ex-01-test
  (testing "T turns the point a quarter turn, so T⁴ is the identity"
    (is (same-numbers? [[0.5 2] [2 -0.5] [-0.5 -2] [-2 0.5] [0.5 2]]
                       (core/trajectory c3/ex-01-transform [(/ 1 2) 2] 4)))))

(deftest ex-02-and-04-test
  (is (= [1 2 0 2 2] (c3/ex-02-transform [2 1 0 2 2])))
  (is (= {[2 1 0 2 2] [1 2 0 2 2], [1 2 0 2 2] [2 1 0 2 2]}
         (core/kinematic-graph c3/ex-02-transform c3/ex-04-operands))))

(deftest ex-05-test
  (is (= [8 -3 1] (c3/ex-05-transform [3 -2 1]))))

(deftest ex-06-test
  (is (same-numbers? [[8 4] [6 6] [6 6]]
                     (core/trajectory c3/ex-06-transform [8 4] 2))))

(deftest ex-08-test
  (is (same-numbers? [[30 34] [28 36] [24 40] [16 48] [0 64]]
                     (core/trajectory c3/ex-08-transform [30 34] 4)))
  (testing "Ex. 10: the total is kept and the gap doubles"
    (doseq [[c d] [[28 36] [26 38] [50 10]]]
      (let [[c' d'] (c3/ex-08-transform [c d])]
        (is (same-numbers? (+ c d) (+ c' d')))
        (is (same-numbers? (* 2 (- c d)) (- c' d')))))))

(deftest ex-11-test
  (is (= [[150 10] [140 20] [120 40] [80 80] [0 160]]
         (core/trajectory c3/ex-11-transform [150 10] 4))))

(deftest ex-14-test
  (testing "after 8 steps the point is back on its ray at 1/16 the size"
    (is (same-numbers? [(/ 10 16) (/ 10 16)]
                       (last (core/trajectory c3/ex-14-transform [10 10] 8))))))

(deftest ex-16-test
  (is (= [[110 110] [120 110] [130 120] [150 130]]
         (core/trajectory c3/ex-16-transform [110 110] 3)))
  (is (= [100 100] (c3/ex-16-transform [100 100]))))

(deftest ex-19-test
  (testing "two steps halve the distance from [100, 100]"
    (let [[w p] (last (core/trajectory c3/ex-19-transform [80 120] 2))]
      (is (same-numbers? [90 110] [w p])))))

(deftest exercise-registry-test
  (doseq [{:keys [id transform initial labels symbols steps]} c3/exercises]
    (testing (str id)
      (is (fn? transform))
      (is (= (count initial) (count labels) (count symbols)))
      (is (= (count initial) (count (transform initial))))
      (is (pos? steps))))
  (is (= (count c3/exercises) (count c3/exercises-by-id))))

(deftest swing-test
  (testing "the toy pendulum comes back after six steps"
    (is (= [[3 0] [0 -3] [-3 -3] [-3 0] [0 3] [3 3] [3 0]]
           (c3/swing-trajectory 3 6))))
  (testing "S.3/11: the angle alone isn't single-valued, angle and velocity are"
    (let [traj (c3/swing-trajectory 3 12)
          by-angle (c3/observed-transitions first traj)
          by-state (c3/observed-transitions identity traj)]
      (is (= #{0 3} (by-angle 3)))
      (is (not (c3/single-valued-record? by-angle)))
      (is (c3/single-valued-record? by-state)))))
