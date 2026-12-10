# gUFO-XLink 1.1

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/xlink#`. Turtle prefix `xlink`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


The pinned edition is XML Linking Language (XLink) Version 1.1, W3C Recommendation 6 May 2010, in `references/REC-xlink11-20100506.html`. No corrigendum is in force. It supersedes XLink 1.0 of 27 June 2001. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file under `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the spine question list. `cq/linking-cq.ttl` is the phase 2 list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies the markup import. `../gufo-citation` supplies the citation vocabulary for `ontology/citations.ttl`. `../gufo-xmlbase` supplies the XML Base import. `../gufo-rfc3987-iri` supplies `iri:IRI`, and `../gufo-rfc3986-uri` is the URI ontology that the IRI ontology imports.

Definitions in the Turtle are original wording. `xlink:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.

## Event-B

The closure is `ontology/linking.ttl`. It imports the spine, `xmlbase:base-uri`, and `iri:IRI` (and, through that, the URI ontology). Markup, Namespaces, XML, CharMod, and XPointer are not imported. Those sentences stay recorded. gufo-markup, gufo-rfc3987-iri, and gufo-xmlbase have no Event-B model. The XML 1.0 machines at `7cf79420a84b4269eefcb16cccf55d3fd5778bee` and the xmlns model are not restated. IRI resolution and the XML Base absolute form stay a shape of the reference and its base, not a phase.

Camille text under `eventb/` is the source. A Rodin save is generated and is not committed. The coverage registries import `https://hiltonroscoe.com/ns/gufo/eventb-coverage#` only. The linking module does not import that vocabulary.

| Development | After-state | Sentence |
| --- | --- | --- |
| `eventb/arc-traversal` | `traversed` | A traversal follows one pair an arc specifies. `onLoad` requires the starting resource to be loaded. `onRequest` also requires a post-loading request. No href, or fewer than two participating resources, leaves the event disabled. |
| `eventb/show-new` | `fresh` | `show="new"` loads the ending resource in a new presentation context. |
| `eventb/show-replace` | `same` | `show="replace"` loads it in the context the starting resource was loaded in. |
| `eventb/linkbase-extract` | `extracted` | Traversing the linkbase arc, when it is not suspended and the ending resource is XML, extracts extended links. Show on that arc is ignored. |
| `eventb/type-default` | `simple` | An element with `href` and no `type` is treated as simple. No event class types that occurrence. |
| `eventb/linkbase-show` | `forcedNone` | An arc taken from a linkbase list is treated as `show="none"` even when another value was specified. |
| `eventb/linkbase-actuate` | `forcedOnLoad` | The same list treats `actuate` as `onLoad`. |

`show` embed, other, and none, and `actuate` other and none, stay unconstrained. A window, a frame, and a pane are examples of one new context, not separate after-states.

The linkbase list is not that extraction flag. Clause 5.1.5 says an application should keep the extended links it has retrieved and should not retrieve a duplicate when a cycle exists. The assignment is `retrieved ≔ retrieved ∪ {link}`. The checker rejects `∪`, and the row `xlink:EventB-rec-retrieved` records that sentence. A missing `from` or `to`, and an extended element with no arc element, stand for every locator and resource label. Those two sentences are `from ≔ locatorLabel ∪ resourceLabel`, recorded as `xlink:EventB-rec-from-union` and `xlink:EventB-rec-noarc-union`, and not weakened to a boolean. The other recorded and left-in-OWL rows are in `eventb/linking-coverage.ttl`.


```
references/                    XLink 1.1, 6 May 2010
ontology/foundational.ttl      Phase 1 spine. Imports gUFO and markup. No domain class
ontology/foundational-abox.ttl Phase 1 examples. Empty
ontology/linking.ttl           Phase 2. Imports XML Base and IRI. The link relator, the elements, and traversal
ontology/linking-abox.ttl      One simple link, its element, one href IRI, and one traversal
ontology/alignment.ttl         alignsWith for the document, element, attribute, link, and traversal
ontology/citations.ttl         Edition record. Not imported by the spine
ontology/clauses.ttl           Leaf manifest
ontology/coverage.ttl          One Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
eventb/                        Camille developments and the Event-B coverage registries
docs/clause-map.md             clause to phase map
tests are under src/test/java
skills/ontology-inconsistency-triage/
skills/eventb-spec-reading/
ci/gate.ps1
```

Write the clause map before adding a class. Generation declares no domain class. Do not fill the empty spine with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, citation, or a shared third ontology in the module comment before the axiom. Modules of this specification import one another. Do not add classes to another specification's namespace.

Each later phase is one module, one A-box, one catalog, and one gate test. A normative production is encoded, or recorded with a rationale that names an expressivity limit.
