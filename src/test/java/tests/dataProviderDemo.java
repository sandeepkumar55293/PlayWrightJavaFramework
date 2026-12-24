package tests;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

public class dataProviderDemo {

    //approach 1
    @DataProvider(name="dataProvide")
    public Object[][] dataPro()
    {

        return new Object[][]{{"sandeep","30"},{"sachin","32"},{"libin","34"}};
    }

    @Test(dataProvider="dataProvide")
    public void printData(String name,String age)
    {
        System.out.println(name);
        System.out.println(age);
    }
    //Above approach is good and basic, but we cant keep trying the parameter
    //So lets use below approach using HashMap

    //Approach 2
    @DataProvider(name="dataProvideHashMap")
    public Object[][] dataProHashMapStyle()
    {
        HashMap<String,String> hs=new HashMap<>();
        hs.put("name","sandeep");
        hs.put("age","30");

        HashMap<String,String> hs2=new HashMap<>();
        hs2.put("name","sandy");
        hs2.put("age","32");

        return new Object[][]{{hs},{hs2}};
    }

    @Test(dataProvider ="dataProvideHashMap")
    public void testWithHashMap(HashMap<String,String> hashmap)
    {
        System.out.println(hashmap);
        System.out.println(hashmap.get("name"));
        System.out.println(hashmap.get("age"));

    }//above one is running like 'for loop' ,like iteration

    //Above one also has disadvantage when it has more data, so
    //We have an another approach 'reading data from Json file'
    //Lets se below

    //Appraoch 3
    //From json file, the data will be made into hashmap by itself and use that data , below code taken from AI(one time Use)
    @DataProvider(name = "jsonData")
    public Object[][] getData() throws IOException, IOException {

        String jsonContent = new String(
                Files.readAllBytes(
                        Paths.get(System.getProperty("user.dir")
                                + "/src/test/resources/TestDataDemo.json")
                )
        );
        Type type = new TypeToken<List<HashMap<String, String>>>() {}.getType();
        List<HashMap<String, String>> list = new Gson().fromJson(jsonContent, type);
        Object[][] table = new Object[list.size()][1];

        for (int i = 0; i < list.size(); i++) {
            table[i][0] = list.get(i);
        }
        return table;
    }

    @Test(dataProvider ="jsonData")
    public void testWithJsonData(HashMap<String,String> hashmap)
    {
        System.out.println(hashmap);
        System.out.println(hashmap.get("name"));
        System.out.println(hashmap.get("age"));

    }

}
