package com.digitalasset.asset.service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.digitalasset.asset.entity.Asset;
import com.digitalasset.asset.repository.AssetRepository;
@Service @Transactional
public class AssetService {
    private final AssetRepository repository;
    public AssetService(AssetRepository repository){this.repository=repository;}
    public Asset createAsset(Asset a){return repository.save(a);}
    @Transactional(readOnly=true) public List<Asset> getAllAssets(){return repository.findAll();}
    @Transactional(readOnly=true) public Asset getAssetById(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Asset not found"));}
    public Asset updateAsset(Long id,Asset a){Asset e=getAssetById(id); e.setName(a.getName());e.setDescription(a.getDescription());e.setAssetType(a.getAssetType());e.setOwner(a.getOwner());e.setLicenseType(a.getLicenseType());e.setPrice(a.getPrice());e.setStatus(a.getStatus());return repository.save(e);}
    public void deleteAsset(Long id){Asset e=getAssetById(id);repository.delete(e);}
}
