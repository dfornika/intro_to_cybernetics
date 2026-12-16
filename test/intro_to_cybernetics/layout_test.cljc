(ns intro-to-cybernetics.layout-test
  (:require [clojure.test :refer [deftest is testing]]
            [intro-to-cybernetics.layout :as layout]
            [intro-to-cybernetics.chapter-04 :as c4]))

(deftest layout-test
  (let [{:keys [positions width height]} (layout/layout c4/kinematic-graph)]
    (is (= (set c4/whole-machine-states) (set (keys positions))))
    (testing "every state sits inside the drawing"
      (is (every? (fn [[x y]] (and (<= 0 x width) (<= 0 y height)))
                  (vals positions))))
    (testing "no two states share a spot"
      (is (= (count positions) (count (set (vals positions))))))))

(deftest arrow-path-test
  (is (string? (layout/arrow-path [0 0] [100 0] {:gap 10})))
  (is (nil? (layout/arrow-path [0 0] [5 0] {:gap 10})))
  (is (string? (layout/self-loop-path [50 50] {}))))

(deftest layout-columns-test
  (let [one-row (layout/layout c4/kinematic-graph)
        two-cols (layout/layout c4/kinematic-graph {:columns 2})]
    (is (< (:width two-cols) (:width one-row)))
    (is (> (:height two-cols) (:height one-row)))
    (is (every? (fn [[x y]] (and (<= 0 x (:width two-cols)) (<= 0 y (:height two-cols))))
                (vals (:positions two-cols))))))

(deftest fixed-point-test
  (testing "nothing is drawn straight above a state that goes to itself,
            where its loop goes"
    (let [graph {:A :D, :B :A, :C :E, :D :D, :E :D}
          {:keys [positions]} (layout/layout graph)
          [xd yd] (positions :D)]
      (is (not-any? (fn [[x y]] (< (- y yd) (- (Math/abs (double (- x xd))))))
                    (vals (dissoc positions :D)))))))
