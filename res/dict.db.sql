BEGIN TRANSACTION;
CREATE TABLE IF NOT EXISTS "lex_id_cf_gloss" (
	"lex"	text,
	"id"	text,
	"cf"	text,
	"glossFR"	text,
	"glossEN"	text,
	"partofspeech"	text
);
CREATE TABLE IF NOT EXISTS "languages" (
	"language"	text
);
CREATE TABLE IF NOT EXISTS "alphabets" (
	"alphabet"	text
);
CREATE TABLE IF NOT EXISTS "letter_correspondence" (
	"local_letter"	text,
	"ascii_correspondence"	text
);
CREATE TABLE IF NOT EXISTS "word_description" (
	"id"	text,
	"definition"	text
);
CREATE TABLE IF NOT EXISTS "word_grammar" (
	"id"	text,
	"grammar"	text
);
CREATE TABLE IF NOT EXISTS "audio_description" (
	"id"	text,
	"cpt_entry"	int,
	"startPosition"	text,
	"audioFileFormat"	text,
	"mediaType"	text,
	"fileName"	text,
	"quality"	text
);
CREATE TABLE IF NOT EXISTS "entry" (
	"id"	text,
	"cpt_entry"	int,
	"partofspeech"	text
);
CREATE TABLE IF NOT EXISTS "illustration" (
	"id"	text,
	"cpt_entry"	int,
	"format"	text,
	"mediaType"	text,
	"fileName"	text
);
CREATE TABLE IF NOT EXISTS "word_definition" (
	"id"	text,
	"lang"	text,
	"definition"	text
);
CREATE TABLE IF NOT EXISTS "word_example" (
	"id"	text,
	"lang"	text,
	"example"	text
);
CREATE TABLE IF NOT EXISTS "dictionary_informations" (
	"line"	text
);
CREATE TABLE IF NOT EXISTS "letters" (
	"str"	text,
	"rank"	float,
	"is_consonant"	boolean,
	"is_initial"	boolean,
	PRIMARY KEY("str")
);
CREATE TABLE IF NOT EXISTS "sense" (
	"id"	text,
	"cpt_entry"	int,
	"sense_id"	text
);
CREATE TABLE IF NOT EXISTS "sense_relation" (
	"sense_id"	text,
	"targets"	text,
	"href"	text,
	"link"	text,
	"semanticRelation"	text
);
CREATE TABLE IF NOT EXISTS "context" (
	"sense_id"	text,
	"num_context"	int,
	"scriptName"	text,
	"writtenForm"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "lemma" (
	"id"	text,
	"cpt_entry"	int,
	"citationForm"	text,
	"scriptName"	text,
	"spellingVariant"	text
);
CREATE TABLE IF NOT EXISTS "definition" (
	"sense_id"	text,
	"definition"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "lemma_html_block" (
	"id"	text,
	"cpt_entry"	int,
	"lemma_html_block"	text
);
CREATE TABLE IF NOT EXISTS "link" (
	"id"	text,
	"target"	text,
	"type"	text
);
CREATE TABLE IF NOT EXISTS "sense_link" (
	"id"	text,
	"target"	text,
	"type"	text,
	"target_id"	text
);
CREATE TABLE IF NOT EXISTS "thesaurus" (
	"sense_id"	text,
	"type"	text,
	"semantic_domain"	text
);
CREATE TABLE IF NOT EXISTS "usage" (
	"sense_id"	text,
	"usage"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "statement" (
	"sense_id"	text,
	"note"	text,
	"noteType"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "variant" (
	"id"	text,
	"variant_form"	text
);
CREATE TABLE IF NOT EXISTS "pdl_pdv" (
	"sense_id"	text,
	"pdl"	text,
	"pdv"	text
);
CREATE TABLE IF NOT EXISTS "scientific_name" (
	"sense_id"	text,
	"scientific_name"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "lex_note" (
	"id"	text,
	"cpt_entry"	int,
	"type"	text,
	"note"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "expression" (
	"sense_id"	text,
	"num_expression"	int,
	"type"	text,
	"text"	text,
	"language"	text
);
CREATE TABLE IF NOT EXISTS "homonym_number" (
	"lex"	text,
	"id"	text,
	"num_homonym"	int
);
COMMIT;
