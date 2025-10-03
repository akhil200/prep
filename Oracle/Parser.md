LLD - Implement a design which can parse different document types

req
parse different doc types like html,csv,xml,json etc.


Entities

Doc
{
    content,type.
}
HTMLDoc,CSVDoc,xmlDoc,Jsondoc;
, parser.


Strategy pattern

ParsingStrategy class
parse() method
subclasses
- HTML,CSV,XML,JSON ParsingStrategy


Parser has a parsingStrategy.
parse(Doc doc){
identify the type of doc and initialise parsingStrategy accordingly.
return parsingStrategy.parse(doc);
}


User 
Doc doc=new HTMLDoc(string content);
Parser parser = new Parser();
parser.parse(doc);

edge cases
validation/exceptions
testing and conc
followup - latency etc.
