(ns intro-to-cybernetics.chapter-02-test
  (:require [clojure.test :refer [deftest is testing]]
            [intro-to-cybernetics.core :as core]
            [intro-to-cybernetics.chapter-02 :as c2]))

(deftest kinds-test
  (let [t {:a :b, :b :c, :c :a}
        m {:a :b, :b :b, :c :a}
        u {:a :b, :b :x}]
    (is (c2/closed? t))
    (is (not (c2/closed? u)))
    (is (= #{:x} (set (c2/strays u))))
    (is (c2/one-one? t))
    (is (c2/many-one? m))
    (is (c2/identity? {:a :a, :b :b}))
    (is (not (c2/identity? t)))))

(deftest matrix-test
  (testing "S.2/10: one + per column, on the row of its transform"
    (let [{:keys [columns rows]} (c2/matrix {:A :A, :B :C, :C :C})]
      (is (= [:A :B :C] columns))
      (is (= [[:A [true false false]]
              [:B [false false false]]
              [:C [false true true]]]
             rows)))))

(deftest product-test
  (let [t {:a :b, :b :c, :c :c}
        u {:a :a, :b :a, :c :b}]
    (testing "UT means T first, then U"
      (is (= {:a :a, :b :b, :c :b} (c2/product u t)))
      (is (= {:a :b, :b :b, :c :c} (c2/product t u))))
    (testing "an undefined product leaves operands out"
      (is (not (c2/product-defined? {:a :a} {:a :b}))))))

(deftest power-test
  (let [t {:a :b, :b :c, :c :a}]
    (is (c2/identity? (c2/power t 0)))
    (is (= t (c2/power t 1)))
    (is (= {:a :c, :b :a, :c :b} (c2/power t 2)))
    (is (c2/identity? (c2/power t 3)))
    (is (= 3 (c2/period t))))
  (testing "S.2/12: an unclosed transformation has no square"
    (is (nil? (c2/power {:a :b, :b :x} 2))))
  (testing "a many-one transformation never returns to the identity"
    (is (nil? (c2/period {:a :b, :b :b})))))

(deftest alphabet-code-test
  (is (= "IBM" (c2/encode 1 "HAL")))
  (is (= "HAL" (c2/encode -1 "IBM")))
  (is (= "B A" (c2/encode 1 "a z")))
  (is (= :Z (keyword (str (c2/alpha \Y)))))
  (testing "S.2/11: the square of the code shifts two places"
    (is (= (c2/encode 2 "CYBERNETICS") (c2/encode 1 (c2/encode 1 "CYBERNETICS")))))
  (is (= 26 (c2/period c2/alpha))))

(deftest elimination-test
  (testing "S.2/13-14: n' = 2n - 3 gives m' = 4m - 9, then m' = 8m - 21"
    (is (= [4 -9] (c2/linear-power 2 -3 2)))
    (is (= [8 -21] (c2/linear-power 2 -3 3))))
  (testing "the eliminated rule agrees with applying the rule k times"
    (doseq [[a b] [[2 -3] [3 1] [1 5] [-1 2]]
            k [0 1 2 5]
            n [0 1 7]]
      (let [[ak bk] (c2/linear-power a b k)]
        (is (= (+ (* ak n) bk)
               (last (core/trajectory (c2/linear-rule a b) n k))))))))

(deftest kinematic-graph-test
  (testing "S.2/17: B → A → D ← E ← C, and D stays at D"
    (let [g (c2/kinematic-graph c2/ex-2-17-U)
          [basin & more] (core/basins g)]
      (is (nil? more))
      (is (= [:D] (:cycle basin)))
      (is (= [:C :E :D :D] (core/trajectory g :C 3)))))
  (is (nil? (c2/kinematic-graph {:a :x}))))

(deftest count-closed-test
  (is (= 4 (c2/count-closed 2)))
  (is (= 27 (c2/count-closed 3))))
