# gUFO-XLink 1.1

A gUFO specification ontology of XML Linking Language (XLink) Version 1.1, W3C Recommendation 6 May 2010. Namespace `https://hiltonroscoe.com/ns/gufo/xlink11#`. Turtle prefix `xlink`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`. The spine declares `cov:clauseNumber` and does not import the vocabulary.

The pinned copy is `references/REC-xlink11-20100506.html`. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file in `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`.

Appendix A.1 cites XML Base (Second Edition), 2009, at the undated latest-version IRI `http://www.w3.org/TR/xmlbase/`. It does not name 28 January 2009. `https://hiltonroscoe.com/ns/gufo/xmlbase#` models XML Base (Second Edition), 28 January 2009. Latest version is not a match, so this repository does not import that ontology. The citation is `ontology/citations.ttl`. The same idea is `markup:alignsWith` in `ontology/alignment.ttl`: the linking element aligns with the XML Base element, and href resolution aligns with the base-URI calculation. The base-URI quality stays `xmlbase:BaseUri`, owned by the XML Base ontology. This ontology does not declare a URI class, an IRI class, or a LEIRI class, and it does not subclass `https://hiltonroscoe.com/ns/gufo/uri#URI`.

A link is a relator. The linking element spells that relator and is not the relator. Traversal is an event.

```sh
./mvnw test
```

The command needs a JDK 25 `JAVA_HOME`. The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the use-rules audit, the competency catalog, clause coverage, and the reference audit. Sibling checkouts `../gufo-markup` and `../gufo-citation` supply those imports. XML, Namespaces, XML Base, the URI ontology, and the IRI ontology are not imported.

Definitions in the Turtle are original wording. `xlink:specQuote` is declared and unused.

```
references/                    pinned 6 May 2010 HTML
ontology/foundational.ttl      spine. Imports gUFO and markup. No domain class
ontology/foundational-abox.ttl empty examples for the spine
ontology/link.ttl              the link, the element, traversal, and the attributes
ontology/link-abox.ttl         one simple link and one extended link
ontology/alignment.ttl         markup:alignsWith. Does not import XML Base
ontology/citations.ttl         edition records. The only import of the citation vocabulary
ontology/clauses.ttl           section manifest
ontology/coverage.ttl          one recorded entry per leaf
docs/clause-map.md             reference rows, then the classes
cq/                            competency-question catalogs the gate executes
```
