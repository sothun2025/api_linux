package com.setec.controller;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import com.setec.WebApiProductApplication;
import com.setec.entities.PostProductDAO;
import com.setec.entities.Product;
import com.setec.entities.PutproductDAO;
import com.setec.repos.ProductRepo;

//import lombok.var;

@RestController
@RequestMapping("/api/products")
public class Mycontroller {

	
    private final WebApiProductApplication webApiProductApplication;
	
	@Autowired
	private ProductRepo productRepo;

    Mycontroller(WebApiProductApplication webApiProductApplication) {
        this.webApiProductApplication = webApiProductApplication;
    }
	
	@GetMapping
	public Object GetAll() {
	    var products = productRepo.findAll();
	    
	    if(products.isEmpty())
	      return ResponseEntity.status(404)
	          .body(Map.of("message","Product is empty"));
	    return productRepo.findAll();
	    
	  }
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	  public ResponseEntity<?> addProduct(@ModelAttribute PostProductDAO postProduct) throws Exception{
	    String uploadDir = new File("myApp/static").getAbsolutePath();
	    File dir = new File(uploadDir);
	    if(!dir.exists()) {
	      dir.mkdirs();
	    }
	    var file = postProduct.getFile();
	    String uniqueName = UUID.randomUUID()+"_"+file.getOriginalFilename();
	    String filePath = Paths.get(uploadDir, uniqueName).toString();
	    
	    file.transferTo(new File(filePath));
	    
	    var product  = new Product();
	    product.setName(postProduct.getName());
	    product.setPrice(postProduct.getPrice());
	    product.setQty(postProduct.getQty());
	    product.setImageUrl("/static/"+uniqueName);
	    
	    productRepo.save(product);
	    
	    if (file == null || file.isEmpty()) {
		      return ResponseEntity.badRequest().body(Map.of("message", "File is required"));
		    }

	    return ResponseEntity.status(201).body(product);
	  }
	@PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	  public ResponseEntity<?> updateProduct(@ModelAttribute PutproductDAO putProduct) 
			  throws Exception	
	
	{
		var product = productRepo.findById(putProduct.getId());
		if(product.isPresent()){
			var update = product.get();
			
			update.setName(putProduct.getName());
			update.setPrice(putProduct.getPrice());
			update.setQty(putProduct.getQty());
			if(putProduct.getFile()!=null) {
				var file = putProduct.getFile();
				    String uploadDir = new File("myApp/static").getAbsolutePath();
				    File dir = new File(uploadDir);
				    if(!dir.exists()) {
				      dir.mkdirs();
				    }
				    
				    String uniqueName = UUID.randomUUID()+"_"+file.getOriginalFilename();
					String filePath = Paths.get(uploadDir, uniqueName).toString();
				    
				    new File("myApp/"+update.getFullImagesUrl()).delete();
				    file.transferTo(new File(filePath));
				    update.setImageUrl("/static/"+uniqueName);
				    
			}
			
			productRepo.save(update);
			return ResponseEntity.status(HttpStatus.ACCEPTED)
					.body(Map.of("message", "product update successful!","product", update));
			
		}
	    return ResponseEntity.status(404)
	    		.body(Map.of("Message","Product id" + putProduct.getId()+"not found"));
	}
	 
	@GetMapping({"/{id}","/id/{id}"})
	public ResponseEntity<?> getById(@PathVariable Integer id){
		var product = productRepo.findById(id);
		if(product.isPresent()) {
			return ResponseEntity.status(HttpStatus.OK)
		    		.body(product.get());
			
		}
		return ResponseEntity.status(404)
	    		.body(Map.of("Message","Product id"+id+"not found"));
	}
	
	@DeleteMapping({"/{id}","/id/{id}"})
	public ResponseEntity<?> deleteById(@PathVariable Integer id){
		var product = productRepo.findById(id);
		if(product.isPresent()) {
			new File("myapp/" +product.get().getImageUrl()).delete();
			
			productRepo.delete(product.get());
			
			return ResponseEntity.status(HttpStatus.ACCEPTED)
		    		.body(Map.of("message", "product id= "+id+" has been deleted!"));
			
		}
		return ResponseEntity.status(404)
	    		.body(Map.of("Message","Product id"+id+"not found"));
	}
	
	
	public WebApiProductApplication getWebApiProductApplication() {
		return webApiProductApplication;
	}
}

