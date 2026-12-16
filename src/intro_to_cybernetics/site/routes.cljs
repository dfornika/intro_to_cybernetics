(ns intro-to-cybernetics.site.routes
  "The site's pages. Routing uses the URL hash (#/chapter-3), which works
  on GitHub Pages with no server set-up.")

(def pages
  [{:id :home      :path ""          :nav "Contents"}
   {:id :chapter-2 :path "chapter-2" :nav "2. Change"}
   {:id :chapter-3 :path "chapter-3" :nav "3. The Determinate Machine"}
   {:id :chapter-4 :path "chapter-4" :nav "4. The Machine with Input"}])

(def ^:private page-by-path
  (into {} (map (juxt :path :id)) pages))

(def ^:private path-by-page
  (into {} (map (juxt :id :path)) pages))

(defn hash->page
  "\"#/chapter-3\" => :chapter-3. Anything unknown goes to :home."
  [hash]
  (let [path (-> (or hash "") (.replace #"^#/?" "") (.replace #"/$" ""))]
    (get page-by-path path :home)))

(defn href [page-id]
  (str "#/" (path-by-page page-id)))
