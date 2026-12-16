import dev.hackkeys.core.*;
import java.util.*;
String esc(Object x) { var b=new StringBuilder(); for(char c:String.valueOf(x).toCharArray()) { if(c>127)b.append(String.format("\\u%04x",(int)c)); else b.append(c); } return b.toString(); }
var m=new LanguageModel(Data.INSTANCE.getTrWords()+" "+PredictionLexicon.INSTANCE.getTurkish(),Data.INSTANCE.getEnWords()+" "+PredictionLexicon.INSTANCE.getEnglish(),2500,PredictionLexicon.INSTANCE.getWeights(),PredictionLexicon.INSTANCE.getBigrams());
for(var p:List.of("kitap","hello","guz","guzel","gunaydin","helo","hellp","teh","wrold","geliyorm","evlerimizden","evlerinizden","cocuklarimizdan")) { boolean tr=!List.of("hello","helo","hellp","teh","wrold").contains(p); System.out.println(p+" => "+esc(m.suggestions(p,null,tr,3))+" auto="+esc(m.autocorrect(p,tr,null))); }
var leak=new LanguageModel("merhaba", "hello",2500,Map.of(),Map.of()); leak.learn("merhaba",null,true); System.out.println("LEARNED en-mer="+leak.suggestions("mer",null,false,3));
var pairs=new LanguageModel("", "good morning evening",2500,Map.of(),Map.of("good\u0002morning",3,"good\u0002evening",2)); System.out.println("BIGRAM before="+pairs.nextWords("good",false,3)); pairs.learn("morning","good",false); System.out.println("BIGRAM after="+pairs.nextWords("good",false,3));
var c=new LanguageModel("", "cat cut",2500,Map.of("cat",100),Map.of("some\u0002cut",100)); System.out.println("CONTEXT legacy visible="+c.suggestions("cot","some",false,3)+" legacy_auto="+c.autocorrect("cot",false,null)); System.out.println("CONTEXT shared decision="+c.decide("cot","some",false,3));
System.out.println("CONTRACTION context="+WordContext.INSTANCE.previous("don't "));
System.out.println("COLD next thank="+m.nextWords("thank",false,3));
/exit
