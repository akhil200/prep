Log Processor - next log processor, log(); - constructor(logprocessor) {this.next log processor = log processor;}
Debug log processor extends - log(); constructor(logprocessor) - super(logprocessor)
info log processor - log(); consturctor(logproccessor){this.nlp=lp;}
error log processor - log(if(level==error)..else{super.log()});consturctor(logproccessor){this.nlp=lp;}


new ELP(new Ilp(new Dlp(null)))
error - info - debug - null

l.log("Error","message");
l.log("info","message");
l.log("debug","message");