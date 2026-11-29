package com.digitalasset.asset.controller;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.service.AssetService;
@RestController @RequestMapping("/api/assets")
public class AssetController {
    private final AssetService service;
    public AssetController(AssetService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Asset create(@Valid @RequestBody Asset a){return service.createAsset(a);}
    @GetMapping public List<Asset> all(){return service.getAllAssets();}
    @GetMapping("/{id}") public Asset one(@PathVariable Long id){return service.getAssetById(id);}
    @PutMapping("/{id}") public Asset update(@PathVariable Long id,@Valid @RequestBody Asset a){return service.updateAsset(id,a);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.deleteAsset(id);}
}
