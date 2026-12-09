package expiryheroai;
import static expiryheroai.RecipeArrays.unique;
public class DonationRecommendationTest {
 public static void main(String[] args){String url="https://example.org/contact";String row="ORG|Example|Charity|Address|Unknown|https://example.org/|Unknown|Ask first|"+url;
 if(DonationRecommendationFeature.parse(row,unique()).size()!=0)throw new AssertionError("No source");
 if(DonationRecommendationFeature.parse(row+"\n"+row,unique(url)).size()!=1)throw new AssertionError("Duplicate");
 if(!DonationRecommendationFeature.parse(row.replace("https://example.org/|","https://other.org/|"),unique(url)).get(0).website.equals(DonationRecommendationFeature.UNKNOWN))throw new AssertionError("Domain mismatch");
 String json="{\"choices\":[{\"message\":{\"content\":\""+row+"\",\"ilmu_server_tool\":[{\"name\":\"web_search\",\"results\":[{\"type\":\"web_search_result\",\"url\":\""+url+"\"}]}]}}]}";
 if(DonationRecommendationFeature.parseResponse(json).size()!=1)throw new AssertionError("Metadata");
 if(DonationRecommendationFeature.safeUrl("javascript:alert(1)"))throw new AssertionError("Unsafe URL");
 if(DonationRecommendationFeature.parse("- **ORG** | Example | Charity | Address | Unknown | https://example.org/ | Unknown | Ask first | [Contact](https://www.example.org/contact/)",unique(url)).size()!=1)throw new AssertionError("Markdown and URL variant");
 if(DonationRecommendationFeature.parse("| Example | Charity | Address | Unknown | https://example.org/ | Unknown | Ask first | "+url+" |",unique(url)).size()!=1)throw new AssertionError("Table row");
 if(DonationRecommendationFeature.parse(row.replace(url,"https://example.org/other"),unique(url)).size()!=0)throw new AssertionError("Different source path");
 System.out.println("Donation recommendation tests passed");}
}
