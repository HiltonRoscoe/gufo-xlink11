# Clause-to-phase map

XML Linking Language (XLink) Version 1.1, W3C Recommendation 6 May 2010. No corrigendum is in force. XLink 1.0 of 27 June 2001 is the superseded recommendation and is a citation, not a second ontology.

Pinned copy: `references/REC-xlink11-20100506.html`. Extractor section ids are in `ontology/extracted-manifest.txt`. Clause numbers below are the recommendation's own numbers.

A link is a relator, as in HyTime. The linking element spells the relator and is not the relator. Traversal is an event. The arc is the rule the traversal follows.

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | The spine |
| markup | Import | The spine. Publication, formal language, constraint, violation, amends, and alignsWith |
| XML 1.0 Fifth Edition, 26 November 2008 | T2. Citation plus `markup:alignsWith`. Cited text is the 2008 latest-version IRI, not that date | `ontology/citations.ttl`, `ontology/alignment.ttl` |
| Namespaces in XML 1.0 Third Edition, 8 December 2009 | T2. Citation plus `markup:alignsWith`. Cited text is 2009 at the latest-version IRI | `ontology/citations.ttl`, `ontology/alignment.ttl` |
| XML Base (Second Edition), 28 January 2009 | Import `https://hiltonroscoe.com/ns/gufo/xmlbase#base-uri` at `01ead489`. The year 2009 is that edition. No second base-URI quality | `ontology/linking.ttl` |
| RFC 3986, January 2005 | T2 citation. Cited text says 2005. No URI class, so no `markup:alignsWith` to `uri:URI` | `ontology/citations.ttl` |
| RFC 3987, January 2005 | Import `https://hiltonroscoe.com/ns/gufo/iri#` at `c67d666`. An href that is an IRI is an individual of `iri:IRI`. No second IRI or URI class | `ontology/linking.ttl` |
| CharMod Fundamentals, 15 February 2005 | Citation. `gufo-charmod` at `eb20dd31`. No character class is declared here | `ontology/citations.ttl` |
| XPointer Framework and element(), 2003 | T4. Citation. `gufo-xpointer` has no ontology | `ontology/citations.ttl` |
| RFC 3023 (2001) | Citation. Not RFC 7303 | `ontology/citations.ttl` |
| HyTime, ISO/IEC 10744:1997 | T2. Cited text is 1992 plus the 1996 annex. `markup:alignsWith` the anchor relator and link traversal, not `hytime:Link` | `ontology/citations.ttl`, `ontology/alignment.ttl` |
| RFC 2119 | Citation | `ontology/citations.ttl` |

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/foundational.ttl` | None. The spine declares no domain class |
| P2 | `ontology/linking.ttl` | 1.1 recorded. 2.1, 2.2, 2.3 encoded. 3 and 3.1 recorded. 3.2, 3.3.1, 3.3.2 encoded. 4.1 through 4.5 recorded. 5.1 through 5.7 encoded. A.1, A.2, B, C, D, E recorded |

Parents 1, 2, 3.3, 4, 5, 5.6, and A are not leaves. Section 5.1 states the extended link and is a leaf; its children are leaves too.

`xlink:RemoteResource` and `xlink:XLinkApplication` are direct `gufo:Kind`s of `gufo:Object`. Each comment says no finer gUFO class applies. No class in this ontology is a quality. No class is a URI.
