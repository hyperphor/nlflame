(defproject nlflame "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "http://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [org.candelbio/multitool "0.1.12"]
                 [com.hyperphor/way "0.1.20"]

                 [org.candelbio/alzabo "1.2.2" :exclusions [hiccup]]
                 [com.datomic/local "1.0.291"]

                 ;; frontend
                 ;; See packge.json for the real ones
                 
                 ;; This should get inherited from way, but is necessary for some reason
                 [thheller/shadow-cljs "3.1.8"] ;TODO maybe only in dev profile
                 [day8.re-frame/tracing "0.6.2"]     ; These were in qay, now not, causing problems, argh
                 [day8.re-frame/re-frame-10x "1.10.1"]


                 ]
  :main ^:skip-aot hyperphor.nlflame.core
  :source-paths ["src/cljc" "src/clj" "src/cljs"] 
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
