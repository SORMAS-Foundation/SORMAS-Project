package de.symeda.sormas.app.backend.sample;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_DEFAULT;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.api.therapy.DrugSusceptibilityType;
import de.symeda.sormas.api.therapy.SusceptibilityMethod;
import de.symeda.sormas.app.backend.common.EmbeddedAdo;
import de.symeda.sormas.app.backend.common.PseudonymizableAdo;

@Entity(name = DrugSusceptibility.TABLE_NAME)
@DatabaseTable(tableName = DrugSusceptibility.TABLE_NAME)
@EmbeddedAdo(nullable = true)
public class DrugSusceptibility extends PseudonymizableAdo {

	private static final long serialVersionUID = 6203184311428842135L;

	public static final String TABLE_NAME = "drugSusceptibility";
	public static final String I18N_PREFIX = "DrugSusceptibility";

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod amikacinMethod;

	public SusceptibilityMethod getAmikacinMethod() {
		return amikacinMethod;
	}

	public void setAmikacinMethod(SusceptibilityMethod amikacinMethod) {
		this.amikacinMethod = amikacinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String amikacinMic;

	public String getAmikacinMic() {
		return amikacinMic;
	}

	public void setAmikacinMic(String amikacinMic) {
		this.amikacinMic = amikacinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType amikacinSusceptibility;

	public DrugSusceptibilityType getAmikacinSusceptibility() {
		return amikacinSusceptibility;
	}

	public void setAmikacinSusceptibility(DrugSusceptibilityType amikacinSusceptibility) {
		this.amikacinSusceptibility = amikacinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ampicillinMethod;

	public SusceptibilityMethod getAmpicillinMethod() {
		return ampicillinMethod;
	}

	public void setAmpicillinMethod(SusceptibilityMethod ampicillinMethod) {
		this.ampicillinMethod = ampicillinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ampicillinMic;

	public String getAmpicillinMic() {
		return ampicillinMic;
	}

	public void setAmpicillinMic(String ampicillinMic) {
		this.ampicillinMic = ampicillinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ampicillinSusceptibility;

	public DrugSusceptibilityType getAmpicillinSusceptibility() {
		return ampicillinSusceptibility;
	}

	public void setAmpicillinSusceptibility(DrugSusceptibilityType ampicillinSusceptibility) {
		this.ampicillinSusceptibility = ampicillinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod azithromycinMethod;

	public SusceptibilityMethod getAzithromycinMethod() {
		return azithromycinMethod;
	}

	public void setAzithromycinMethod(SusceptibilityMethod azithromycinMethod) {
		this.azithromycinMethod = azithromycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String azithromycinMic;

	public String getAzithromycinMic() {
		return azithromycinMic;
	}

	public void setAzithromycinMic(String azithromycinMic) {
		this.azithromycinMic = azithromycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType azithromycinSusceptibility;

	public DrugSusceptibilityType getAzithromycinSusceptibility() {
		return azithromycinSusceptibility;
	}

	public void setAzithromycinSusceptibility(DrugSusceptibilityType azithromycinSusceptibility) {
		this.azithromycinSusceptibility = azithromycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod bedaquilineMethod;

	public SusceptibilityMethod getBedaquilineMethod() {
		return bedaquilineMethod;
	}

	public void setBedaquilineMethod(SusceptibilityMethod bedaquilineMethod) {
		this.bedaquilineMethod = bedaquilineMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String bedaquilineMic;

	public String getBedaquilineMic() {
		return bedaquilineMic;
	}

	public void setBedaquilineMic(String bedaquilineMic) {
		this.bedaquilineMic = bedaquilineMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType bedaquilineSusceptibility;

	public DrugSusceptibilityType getBedaquilineSusceptibility() {
		return bedaquilineSusceptibility;
	}

	public void setBedaquilineSusceptibility(DrugSusceptibilityType bedaquilineSusceptibility) {
		this.bedaquilineSusceptibility = bedaquilineSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod capreomycinMethod;

	public SusceptibilityMethod getCapreomycinMethod() {
		return capreomycinMethod;
	}

	public void setCapreomycinMethod(SusceptibilityMethod capreomycinMethod) {
		this.capreomycinMethod = capreomycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String capreomycinMic;

	public String getCapreomycinMic() {
		return capreomycinMic;
	}

	public void setCapreomycinMic(String capreomycinMic) {
		this.capreomycinMic = capreomycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType capreomycinSusceptibility;

	public DrugSusceptibilityType getCapreomycinSusceptibility() {
		return capreomycinSusceptibility;
	}

	public void setCapreomycinSusceptibility(DrugSusceptibilityType capreomycinSusceptibility) {
		this.capreomycinSusceptibility = capreomycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod cefiximeMethod;

	public SusceptibilityMethod getCefiximeMethod() {
		return cefiximeMethod;
	}

	public void setCefiximeMethod(SusceptibilityMethod cefiximeMethod) {
		this.cefiximeMethod = cefiximeMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String cefiximeMic;

	public String getCefiximeMic() {
		return cefiximeMic;
	}

	public void setCefiximeMic(String cefiximeMic) {
		this.cefiximeMic = cefiximeMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType cefiximeSusceptibility;

	public DrugSusceptibilityType getCefiximeSusceptibility() {
		return cefiximeSusceptibility;
	}

	public void setCefiximeSusceptibility(DrugSusceptibilityType cefiximeSusceptibility) {
		this.cefiximeSusceptibility = cefiximeSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod cefotaximeMethod;

	public SusceptibilityMethod getCefotaximeMethod() {
		return cefotaximeMethod;
	}

	public void setCefotaximeMethod(SusceptibilityMethod cefotaximeMethod) {
		this.cefotaximeMethod = cefotaximeMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String cefotaximeMic;

	public String getCefotaximeMic() {
		return cefotaximeMic;
	}

	public void setCefotaximeMic(String cefotaximeMic) {
		this.cefotaximeMic = cefotaximeMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType cefotaximeSusceptibility;

	public DrugSusceptibilityType getCefotaximeSusceptibility() {
		return cefotaximeSusceptibility;
	}

	public void setCefotaximeSusceptibility(DrugSusceptibilityType cefotaximeSusceptibility) {
		this.cefotaximeSusceptibility = cefotaximeSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ceftazidimeMethod;

	public SusceptibilityMethod getCeftazidimeMethod() {
		return ceftazidimeMethod;
	}

	public void setCeftazidimeMethod(SusceptibilityMethod ceftazidimeMethod) {
		this.ceftazidimeMethod = ceftazidimeMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ceftazidimeMic;

	public String getCeftazidimeMic() {
		return ceftazidimeMic;
	}

	public void setCeftazidimeMic(String ceftazidimeMic) {
		this.ceftazidimeMic = ceftazidimeMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ceftazidimeSusceptibility;

	public DrugSusceptibilityType getCeftazidimeSusceptibility() {
		return ceftazidimeSusceptibility;
	}

	public void setCeftazidimeSusceptibility(DrugSusceptibilityType ceftazidimeSusceptibility) {
		this.ceftazidimeSusceptibility = ceftazidimeSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ceftriaxoneMethod;

	public SusceptibilityMethod getCeftriaxoneMethod() {
		return ceftriaxoneMethod;
	}

	public void setCeftriaxoneMethod(SusceptibilityMethod ceftriaxoneMethod) {
		this.ceftriaxoneMethod = ceftriaxoneMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ceftriaxoneMic;

	public String getCeftriaxoneMic() {
		return ceftriaxoneMic;
	}

	public void setCeftriaxoneMic(String ceftriaxoneMic) {
		this.ceftriaxoneMic = ceftriaxoneMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ceftriaxoneSusceptibility;

	public DrugSusceptibilityType getCeftriaxoneSusceptibility() {
		return ceftriaxoneSusceptibility;
	}

	public void setCeftriaxoneSusceptibility(DrugSusceptibilityType ceftriaxoneSusceptibility) {
		this.ceftriaxoneSusceptibility = ceftriaxoneSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ciprofloxacinMethod;

	public SusceptibilityMethod getCiprofloxacinMethod() {
		return ciprofloxacinMethod;
	}

	public void setCiprofloxacinMethod(SusceptibilityMethod ciprofloxacinMethod) {
		this.ciprofloxacinMethod = ciprofloxacinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ciprofloxacinMic;

	public String getCiprofloxacinMic() {
		return ciprofloxacinMic;
	}

	public void setCiprofloxacinMic(String ciprofloxacinMic) {
		this.ciprofloxacinMic = ciprofloxacinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ciprofloxacinSusceptibility;

	public DrugSusceptibilityType getCiprofloxacinSusceptibility() {
		return ciprofloxacinSusceptibility;
	}

	public void setCiprofloxacinSusceptibility(DrugSusceptibilityType ciprofloxacinSusceptibility) {
		this.ciprofloxacinSusceptibility = ciprofloxacinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod clindamycinMethod;

	public SusceptibilityMethod getClindamycinMethod() {
		return clindamycinMethod;
	}

	public void setClindamycinMethod(SusceptibilityMethod clindamycinMethod) {
		this.clindamycinMethod = clindamycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String clindamycinMic;

	public String getClindamycinMic() {
		return clindamycinMic;
	}

	public void setClindamycinMic(String clindamycinMic) {
		this.clindamycinMic = clindamycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType clindamycinSusceptibility;

	public DrugSusceptibilityType getClindamycinSusceptibility() {
		return clindamycinSusceptibility;
	}

	public void setClindamycinSusceptibility(DrugSusceptibilityType clindamycinSusceptibility) {
		this.clindamycinSusceptibility = clindamycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod clofazimineMethod;

	public SusceptibilityMethod getClofazimineMethod() {
		return clofazimineMethod;
	}

	public void setClofazimineMethod(SusceptibilityMethod clofazimineMethod) {
		this.clofazimineMethod = clofazimineMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String clofazimineMic;

	public String getClofazimineMic() {
		return clofazimineMic;
	}

	public void setClofazimineMic(String clofazimineMic) {
		this.clofazimineMic = clofazimineMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType clofazimineSusceptibility;

	public DrugSusceptibilityType getClofazimineSusceptibility() {
		return clofazimineSusceptibility;
	}

	public void setClofazimineSusceptibility(DrugSusceptibilityType clofazimineSusceptibility) {
		this.clofazimineSusceptibility = clofazimineSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod delamanidMethod;

	public SusceptibilityMethod getDelamanidMethod() {
		return delamanidMethod;
	}

	public void setDelamanidMethod(SusceptibilityMethod delamanidMethod) {
		this.delamanidMethod = delamanidMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String delamanidMic;

	public String getDelamanidMic() {
		return delamanidMic;
	}

	public void setDelamanidMic(String delamanidMic) {
		this.delamanidMic = delamanidMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType delamanidSusceptibility;

	public DrugSusceptibilityType getDelamanidSusceptibility() {
		return delamanidSusceptibility;
	}

	public void setDelamanidSusceptibility(DrugSusceptibilityType delamanidSusceptibility) {
		this.delamanidSusceptibility = delamanidSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod erythromycinMethod;

	public SusceptibilityMethod getErythromycinMethod() {
		return erythromycinMethod;
	}

	public void setErythromycinMethod(SusceptibilityMethod erythromycinMethod) {
		this.erythromycinMethod = erythromycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String erythromycinMic;

	public String getErythromycinMic() {
		return erythromycinMic;
	}

	public void setErythromycinMic(String erythromycinMic) {
		this.erythromycinMic = erythromycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType erythromycinSusceptibility;

	public DrugSusceptibilityType getErythromycinSusceptibility() {
		return erythromycinSusceptibility;
	}

	public void setErythromycinSusceptibility(DrugSusceptibilityType erythromycinSusceptibility) {
		this.erythromycinSusceptibility = erythromycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ethambutolMethod;

	public SusceptibilityMethod getEthambutolMethod() {
		return ethambutolMethod;
	}

	public void setEthambutolMethod(SusceptibilityMethod ethambutolMethod) {
		this.ethambutolMethod = ethambutolMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ethambutolMic;

	public String getEthambutolMic() {
		return ethambutolMic;
	}

	public void setEthambutolMic(String ethambutolMic) {
		this.ethambutolMic = ethambutolMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ethambutolSusceptibility;

	public DrugSusceptibilityType getEthambutolSusceptibility() {
		return ethambutolSusceptibility;
	}

	public void setEthambutolSusceptibility(DrugSusceptibilityType ethambutolSusceptibility) {
		this.ethambutolSusceptibility = ethambutolSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ethionamideMethod;

	public SusceptibilityMethod getEthionamideMethod() {
		return ethionamideMethod;
	}

	public void setEthionamideMethod(SusceptibilityMethod ethionamideMethod) {
		this.ethionamideMethod = ethionamideMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ethionamideMic;

	public String getEthionamideMic() {
		return ethionamideMic;
	}

	public void setEthionamideMic(String ethionamideMic) {
		this.ethionamideMic = ethionamideMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ethionamideSusceptibility;

	public DrugSusceptibilityType getEthionamideSusceptibility() {
		return ethionamideSusceptibility;
	}

	public void setEthionamideSusceptibility(DrugSusceptibilityType ethionamideSusceptibility) {
		this.ethionamideSusceptibility = ethionamideSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod gatifloxacinMethod;

	public SusceptibilityMethod getGatifloxacinMethod() {
		return gatifloxacinMethod;
	}

	public void setGatifloxacinMethod(SusceptibilityMethod gatifloxacinMethod) {
		this.gatifloxacinMethod = gatifloxacinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String gatifloxacinMic;

	public String getGatifloxacinMic() {
		return gatifloxacinMic;
	}

	public void setGatifloxacinMic(String gatifloxacinMic) {
		this.gatifloxacinMic = gatifloxacinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType gatifloxacinSusceptibility;

	public DrugSusceptibilityType getGatifloxacinSusceptibility() {
		return gatifloxacinSusceptibility;
	}

	public void setGatifloxacinSusceptibility(DrugSusceptibilityType gatifloxacinSusceptibility) {
		this.gatifloxacinSusceptibility = gatifloxacinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod gentamicinMethod;

	public SusceptibilityMethod getGentamicinMethod() {
		return gentamicinMethod;
	}

	public void setGentamicinMethod(SusceptibilityMethod gentamicinMethod) {
		this.gentamicinMethod = gentamicinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String gentamicinMic;

	public String getGentamicinMic() {
		return gentamicinMic;
	}

	public void setGentamicinMic(String gentamicinMic) {
		this.gentamicinMic = gentamicinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType gentamicinSusceptibility;

	public DrugSusceptibilityType getGentamicinSusceptibility() {
		return gentamicinSusceptibility;
	}

	public void setGentamicinSusceptibility(DrugSusceptibilityType gentamicinSusceptibility) {
		this.gentamicinSusceptibility = gentamicinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod isoniazidMethod;

	public SusceptibilityMethod getIsoniazidMethod() {
		return isoniazidMethod;
	}

	public void setIsoniazidMethod(SusceptibilityMethod isoniazidMethod) {
		this.isoniazidMethod = isoniazidMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String isoniazidMic;

	public String getIsoniazidMic() {
		return isoniazidMic;
	}

	public void setIsoniazidMic(String isoniazidMic) {
		this.isoniazidMic = isoniazidMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType isoniazidSusceptibility;

	public DrugSusceptibilityType getIsoniazidSusceptibility() {
		return isoniazidSusceptibility;
	}

	public void setIsoniazidSusceptibility(DrugSusceptibilityType isoniazidSusceptibility) {
		this.isoniazidSusceptibility = isoniazidSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod kanamycinMethod;

	public SusceptibilityMethod getKanamycinMethod() {
		return kanamycinMethod;
	}

	public void setKanamycinMethod(SusceptibilityMethod kanamycinMethod) {
		this.kanamycinMethod = kanamycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String kanamycinMic;

	public String getKanamycinMic() {
		return kanamycinMic;
	}

	public void setKanamycinMic(String kanamycinMic) {
		this.kanamycinMic = kanamycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType kanamycinSusceptibility;

	public DrugSusceptibilityType getKanamycinSusceptibility() {
		return kanamycinSusceptibility;
	}

	public void setKanamycinSusceptibility(DrugSusceptibilityType kanamycinSusceptibility) {
		this.kanamycinSusceptibility = kanamycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod levofloxacinMethod;

	public SusceptibilityMethod getLevofloxacinMethod() {
		return levofloxacinMethod;
	}

	public void setLevofloxacinMethod(SusceptibilityMethod levofloxacinMethod) {
		this.levofloxacinMethod = levofloxacinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String levofloxacinMic;

	public String getLevofloxacinMic() {
		return levofloxacinMic;
	}

	public void setLevofloxacinMic(String levofloxacinMic) {
		this.levofloxacinMic = levofloxacinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType levofloxacinSusceptibility;

	public DrugSusceptibilityType getLevofloxacinSusceptibility() {
		return levofloxacinSusceptibility;
	}

	public void setLevofloxacinSusceptibility(DrugSusceptibilityType levofloxacinSusceptibility) {
		this.levofloxacinSusceptibility = levofloxacinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod linezolidMethod;

	public SusceptibilityMethod getLinezolidMethod() {
		return linezolidMethod;
	}

	public void setLinezolidMethod(SusceptibilityMethod linezolidMethod) {
		this.linezolidMethod = linezolidMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String linezolidMic;

	public String getLinezolidMic() {
		return linezolidMic;
	}

	public void setLinezolidMic(String linezolidMic) {
		this.linezolidMic = linezolidMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType linezolidSusceptibility;

	public DrugSusceptibilityType getLinezolidSusceptibility() {
		return linezolidSusceptibility;
	}

	public void setLinezolidSusceptibility(DrugSusceptibilityType linezolidSusceptibility) {
		this.linezolidSusceptibility = linezolidSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod meropenemMethod;

	public SusceptibilityMethod getMeropenemMethod() {
		return meropenemMethod;
	}

	public void setMeropenemMethod(SusceptibilityMethod meropenemMethod) {
		this.meropenemMethod = meropenemMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String meropenemMic;

	public String getMeropenemMic() {
		return meropenemMic;
	}

	public void setMeropenemMic(String meropenemMic) {
		this.meropenemMic = meropenemMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType meropenemSusceptibility;

	public DrugSusceptibilityType getMeropenemSusceptibility() {
		return meropenemSusceptibility;
	}

	public void setMeropenemSusceptibility(DrugSusceptibilityType meropenemSusceptibility) {
		this.meropenemSusceptibility = meropenemSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod moxifloxacinMethod;

	public SusceptibilityMethod getMoxifloxacinMethod() {
		return moxifloxacinMethod;
	}

	public void setMoxifloxacinMethod(SusceptibilityMethod moxifloxacinMethod) {
		this.moxifloxacinMethod = moxifloxacinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String moxifloxacinMic;

	public String getMoxifloxacinMic() {
		return moxifloxacinMic;
	}

	public void setMoxifloxacinMic(String moxifloxacinMic) {
		this.moxifloxacinMic = moxifloxacinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType moxifloxacinSusceptibility;

	public DrugSusceptibilityType getMoxifloxacinSusceptibility() {
		return moxifloxacinSusceptibility;
	}

	public void setMoxifloxacinSusceptibility(DrugSusceptibilityType moxifloxacinSusceptibility) {
		this.moxifloxacinSusceptibility = moxifloxacinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod ofloxacinMethod;

	public SusceptibilityMethod getOfloxacinMethod() {
		return ofloxacinMethod;
	}

	public void setOfloxacinMethod(SusceptibilityMethod ofloxacinMethod) {
		this.ofloxacinMethod = ofloxacinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String ofloxacinMic;

	public String getOfloxacinMic() {
		return ofloxacinMic;
	}

	public void setOfloxacinMic(String ofloxacinMic) {
		this.ofloxacinMic = ofloxacinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType ofloxacinSusceptibility;

	public DrugSusceptibilityType getOfloxacinSusceptibility() {
		return ofloxacinSusceptibility;
	}

	public void setOfloxacinSusceptibility(DrugSusceptibilityType ofloxacinSusceptibility) {
		this.ofloxacinSusceptibility = ofloxacinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod penicillinMethod;

	public SusceptibilityMethod getPenicillinMethod() {
		return penicillinMethod;
	}

	public void setPenicillinMethod(SusceptibilityMethod penicillinMethod) {
		this.penicillinMethod = penicillinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String penicillinMic;

	public String getPenicillinMic() {
		return penicillinMic;
	}

	public void setPenicillinMic(String penicillinMic) {
		this.penicillinMic = penicillinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType penicillinSusceptibility;

	public DrugSusceptibilityType getPenicillinSusceptibility() {
		return penicillinSusceptibility;
	}

	public void setPenicillinSusceptibility(DrugSusceptibilityType penicillinSusceptibility) {
		this.penicillinSusceptibility = penicillinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod pretomanidMethod;

	public SusceptibilityMethod getPretomanidMethod() {
		return pretomanidMethod;
	}

	public void setPretomanidMethod(SusceptibilityMethod pretomanidMethod) {
		this.pretomanidMethod = pretomanidMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String pretomanidMic;

	public String getPretomanidMic() {
		return pretomanidMic;
	}

	public void setPretomanidMic(String pretomanidMic) {
		this.pretomanidMic = pretomanidMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType pretomanidSusceptibility;

	public DrugSusceptibilityType getPretomanidSusceptibility() {
		return pretomanidSusceptibility;
	}

	public void setPretomanidSusceptibility(DrugSusceptibilityType pretomanidSusceptibility) {
		this.pretomanidSusceptibility = pretomanidSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod pyrazinamideMethod;

	public SusceptibilityMethod getPyrazinamideMethod() {
		return pyrazinamideMethod;
	}

	public void setPyrazinamideMethod(SusceptibilityMethod pyrazinamideMethod) {
		this.pyrazinamideMethod = pyrazinamideMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String pyrazinamideMic;

	public String getPyrazinamideMic() {
		return pyrazinamideMic;
	}

	public void setPyrazinamideMic(String pyrazinamideMic) {
		this.pyrazinamideMic = pyrazinamideMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType pyrazinamideSusceptibility;

	public DrugSusceptibilityType getPyrazinamideSusceptibility() {
		return pyrazinamideSusceptibility;
	}

	public void setPyrazinamideSusceptibility(DrugSusceptibilityType pyrazinamideSusceptibility) {
		this.pyrazinamideSusceptibility = pyrazinamideSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod rifampicinMethod;

	public SusceptibilityMethod getRifampicinMethod() {
		return rifampicinMethod;
	}

	public void setRifampicinMethod(SusceptibilityMethod rifampicinMethod) {
		this.rifampicinMethod = rifampicinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String rifampicinMic;

	public String getRifampicinMic() {
		return rifampicinMic;
	}

	public void setRifampicinMic(String rifampicinMic) {
		this.rifampicinMic = rifampicinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType rifampicinSusceptibility;

	public DrugSusceptibilityType getRifampicinSusceptibility() {
		return rifampicinSusceptibility;
	}

	public void setRifampicinSusceptibility(DrugSusceptibilityType rifampicinSusceptibility) {
		this.rifampicinSusceptibility = rifampicinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod spectinomycinMethod;

	public SusceptibilityMethod getSpectinomycinMethod() {
		return spectinomycinMethod;
	}

	public void setSpectinomycinMethod(SusceptibilityMethod spectinomycinMethod) {
		this.spectinomycinMethod = spectinomycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String spectinomycinMic;

	public String getSpectinomycinMic() {
		return spectinomycinMic;
	}

	public void setSpectinomycinMic(String spectinomycinMic) {
		this.spectinomycinMic = spectinomycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType spectinomycinSusceptibility;

	public DrugSusceptibilityType getSpectinomycinSusceptibility() {
		return spectinomycinSusceptibility;
	}

	public void setSpectinomycinSusceptibility(DrugSusceptibilityType spectinomycinSusceptibility) {
		this.spectinomycinSusceptibility = spectinomycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod streptomycinMethod;

	public SusceptibilityMethod getStreptomycinMethod() {
		return streptomycinMethod;
	}

	public void setStreptomycinMethod(SusceptibilityMethod streptomycinMethod) {
		this.streptomycinMethod = streptomycinMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String streptomycinMic;

	public String getStreptomycinMic() {
		return streptomycinMic;
	}

	public void setStreptomycinMic(String streptomycinMic) {
		this.streptomycinMic = streptomycinMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType streptomycinSusceptibility;

	public DrugSusceptibilityType getStreptomycinSusceptibility() {
		return streptomycinSusceptibility;
	}

	public void setStreptomycinSusceptibility(DrugSusceptibilityType streptomycinSusceptibility) {
		this.streptomycinSusceptibility = streptomycinSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod tetracyclineMethod;

	public SusceptibilityMethod getTetracyclineMethod() {
		return tetracyclineMethod;
	}

	public void setTetracyclineMethod(SusceptibilityMethod tetracyclineMethod) {
		this.tetracyclineMethod = tetracyclineMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String tetracyclineMic;

	public String getTetracyclineMic() {
		return tetracyclineMic;
	}

	public void setTetracyclineMic(String tetracyclineMic) {
		this.tetracyclineMic = tetracyclineMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType tetracyclineSusceptibility;

	public DrugSusceptibilityType getTetracyclineSusceptibility() {
		return tetracyclineSusceptibility;
	}

	public void setTetracyclineSusceptibility(DrugSusceptibilityType tetracyclineSusceptibility) {
		this.tetracyclineSusceptibility = tetracyclineSusceptibility;
	}

	@Enumerated(EnumType.STRING)
	private SusceptibilityMethod trimethoprimSulfamethoxazoleMethod;

	public SusceptibilityMethod getTrimethoprimSulfamethoxazoleMethod() {
		return trimethoprimSulfamethoxazoleMethod;
	}

	public void setTrimethoprimSulfamethoxazoleMethod(SusceptibilityMethod trimethoprimSulfamethoxazoleMethod) {
		this.trimethoprimSulfamethoxazoleMethod = trimethoprimSulfamethoxazoleMethod;
	}

	@Column(length = CHARACTER_LIMIT_DEFAULT)
	private String trimethoprimSulfamethoxazoleMic;

	public String getTrimethoprimSulfamethoxazoleMic() {
		return trimethoprimSulfamethoxazoleMic;
	}

	public void setTrimethoprimSulfamethoxazoleMic(String trimethoprimSulfamethoxazoleMic) {
		this.trimethoprimSulfamethoxazoleMic = trimethoprimSulfamethoxazoleMic;
	}

	@Enumerated(EnumType.STRING)
	private DrugSusceptibilityType trimethoprimSulfamethoxazoleSusceptibility;

	public DrugSusceptibilityType getTrimethoprimSulfamethoxazoleSusceptibility() {
		return trimethoprimSulfamethoxazoleSusceptibility;
	}

	public void setTrimethoprimSulfamethoxazoleSusceptibility(DrugSusceptibilityType trimethoprimSulfamethoxazoleSusceptibility) {
		this.trimethoprimSulfamethoxazoleSusceptibility = trimethoprimSulfamethoxazoleSusceptibility;
	}
}
