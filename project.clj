(defproject nlflame "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "http://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [org.candelbio/multitool "0.1.12"]
                 [com.hyperphor/way "0.1.19"]
                 [cheshire "5.13.0"]    ;fixes json parsing in http client
                 [org.candelbio/alzabo "1.2.1" :exclusions [hiccup]]

                 ;; frontend
                 ;; See packge.json for the real ones
                 
                 ;; This should get inherited from way, but is necessary for some reason
                 [thheller/shadow-cljs "3.1.8"] ;TODO maybe only in dev profile
                 [day8.re-frame/tracing "0.6.2"]     ; These were in qay, now not, causing problems, argh
                 [day8.re-frame/re-frame-10x "1.10.1"]


                 ]
  :main ^:skip-aot nlflame.core
  :source-paths ["src/cljc" "src/clj" "src/cljs"] 
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
