package edu.hrbeu.redresources.vo.portal;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PortalResourceDetailVO extends PortalResourceVO {

    private List<ResourceFileVO> files;
    private List<RelatedResourceVO> relatedResources;
}
