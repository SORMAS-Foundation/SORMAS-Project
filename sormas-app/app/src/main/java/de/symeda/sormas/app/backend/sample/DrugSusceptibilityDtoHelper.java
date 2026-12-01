package de.symeda.sormas.app.backend.sample;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import de.symeda.sormas.api.PostResponse;
import de.symeda.sormas.api.therapy.DrugSusceptibilityDto;
import de.symeda.sormas.app.backend.common.AdoDtoHelper;
import de.symeda.sormas.app.rest.NoConnectionException;
import retrofit2.Call;

public class DrugSusceptibilityDtoHelper extends AdoDtoHelper<DrugSusceptibility, DrugSusceptibilityDto> {

	// Same rule as the server's DrugSusceptibilityMapper.hasData
	private static final List<Field> DRUG_RESULT_FIELDS = Arrays.stream(DrugSusceptibilityDto.class.getDeclaredFields())
		.filter(field -> !field.isSynthetic() && !Modifier.isStatic(field.getModifiers()))
		.peek(field -> field.setAccessible(true))
		.collect(Collectors.toList());

	public static boolean hasData(DrugSusceptibilityDto dto) {
		return dto != null && DRUG_RESULT_FIELDS.stream().anyMatch(field -> readField(field, dto) != null);
	}

	private static Object readField(Field field, DrugSusceptibilityDto dto) {
		try {
			return field.get(dto);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@Override
	protected Class<DrugSusceptibility> getAdoClass() {
		return DrugSusceptibility.class;
	}

	@Override
	protected Class<DrugSusceptibilityDto> getDtoClass() {
		return DrugSusceptibilityDto.class;
	}

	@Override
	protected Call<List<DrugSusceptibilityDto>> pullAllSince(long since, Integer size, String lastSynchronizedUuid) throws NoConnectionException {
		throw new UnsupportedOperationException("Entity is embedded");
	}

	@Override
	protected Call<List<DrugSusceptibilityDto>> pullByUuids(List<String> uuids) throws NoConnectionException {
		throw new UnsupportedOperationException("Entity is embedded");
	}

	@Override
	protected Call<List<PostResponse>> pushAll(List<DrugSusceptibilityDto> drugSusceptibilityDtos) throws NoConnectionException {
		throw new UnsupportedOperationException("Entity is embedded");
	}

	@Override
	public void fillInnerFromDto(DrugSusceptibility target, DrugSusceptibilityDto source) {

		target.setAmikacinMethod(source.getAmikacinMethod());
		target.setAmikacinMic(source.getAmikacinMic());
		target.setAmikacinSusceptibility(source.getAmikacinSusceptibility());
		target.setAmpicillinMethod(source.getAmpicillinMethod());
		target.setAmpicillinMic(source.getAmpicillinMic());
		target.setAmpicillinSusceptibility(source.getAmpicillinSusceptibility());
		target.setAzithromycinMethod(source.getAzithromycinMethod());
		target.setAzithromycinMic(source.getAzithromycinMic());
		target.setAzithromycinSusceptibility(source.getAzithromycinSusceptibility());
		target.setBedaquilineMethod(source.getBedaquilineMethod());
		target.setBedaquilineMic(source.getBedaquilineMic());
		target.setBedaquilineSusceptibility(source.getBedaquilineSusceptibility());
		target.setCapreomycinMethod(source.getCapreomycinMethod());
		target.setCapreomycinMic(source.getCapreomycinMic());
		target.setCapreomycinSusceptibility(source.getCapreomycinSusceptibility());
		target.setCefiximeMethod(source.getCefiximeMethod());
		target.setCefiximeMic(source.getCefiximeMic());
		target.setCefiximeSusceptibility(source.getCefiximeSusceptibility());
		target.setCefotaximeMethod(source.getCefotaximeMethod());
		target.setCefotaximeMic(source.getCefotaximeMic());
		target.setCefotaximeSusceptibility(source.getCefotaximeSusceptibility());
		target.setCeftazidimeMethod(source.getCeftazidimeMethod());
		target.setCeftazidimeMic(source.getCeftazidimeMic());
		target.setCeftazidimeSusceptibility(source.getCeftazidimeSusceptibility());
		target.setCeftriaxoneMethod(source.getCeftriaxoneMethod());
		target.setCeftriaxoneMic(source.getCeftriaxoneMic());
		target.setCeftriaxoneSusceptibility(source.getCeftriaxoneSusceptibility());
		target.setCiprofloxacinMethod(source.getCiprofloxacinMethod());
		target.setCiprofloxacinMic(source.getCiprofloxacinMic());
		target.setCiprofloxacinSusceptibility(source.getCiprofloxacinSusceptibility());
		target.setClindamycinMethod(source.getClindamycinMethod());
		target.setClindamycinMic(source.getClindamycinMic());
		target.setClindamycinSusceptibility(source.getClindamycinSusceptibility());
		target.setClofazimineMethod(source.getClofazimineMethod());
		target.setClofazimineMic(source.getClofazimineMic());
		target.setClofazimineSusceptibility(source.getClofazimineSusceptibility());
		target.setDelamanidMethod(source.getDelamanidMethod());
		target.setDelamanidMic(source.getDelamanidMic());
		target.setDelamanidSusceptibility(source.getDelamanidSusceptibility());
		target.setErythromycinMethod(source.getErythromycinMethod());
		target.setErythromycinMic(source.getErythromycinMic());
		target.setErythromycinSusceptibility(source.getErythromycinSusceptibility());
		target.setEthambutolMethod(source.getEthambutolMethod());
		target.setEthambutolMic(source.getEthambutolMic());
		target.setEthambutolSusceptibility(source.getEthambutolSusceptibility());
		target.setEthionamideMethod(source.getEthionamideMethod());
		target.setEthionamideMic(source.getEthionamideMic());
		target.setEthionamideSusceptibility(source.getEthionamideSusceptibility());
		target.setGatifloxacinMethod(source.getGatifloxacinMethod());
		target.setGatifloxacinMic(source.getGatifloxacinMic());
		target.setGatifloxacinSusceptibility(source.getGatifloxacinSusceptibility());
		target.setGentamicinMethod(source.getGentamicinMethod());
		target.setGentamicinMic(source.getGentamicinMic());
		target.setGentamicinSusceptibility(source.getGentamicinSusceptibility());
		target.setIsoniazidMethod(source.getIsoniazidMethod());
		target.setIsoniazidMic(source.getIsoniazidMic());
		target.setIsoniazidSusceptibility(source.getIsoniazidSusceptibility());
		target.setKanamycinMethod(source.getKanamycinMethod());
		target.setKanamycinMic(source.getKanamycinMic());
		target.setKanamycinSusceptibility(source.getKanamycinSusceptibility());
		target.setLevofloxacinMethod(source.getLevofloxacinMethod());
		target.setLevofloxacinMic(source.getLevofloxacinMic());
		target.setLevofloxacinSusceptibility(source.getLevofloxacinSusceptibility());
		target.setLinezolidMethod(source.getLinezolidMethod());
		target.setLinezolidMic(source.getLinezolidMic());
		target.setLinezolidSusceptibility(source.getLinezolidSusceptibility());
		target.setMeropenemMethod(source.getMeropenemMethod());
		target.setMeropenemMic(source.getMeropenemMic());
		target.setMeropenemSusceptibility(source.getMeropenemSusceptibility());
		target.setMoxifloxacinMethod(source.getMoxifloxacinMethod());
		target.setMoxifloxacinMic(source.getMoxifloxacinMic());
		target.setMoxifloxacinSusceptibility(source.getMoxifloxacinSusceptibility());
		target.setOfloxacinMethod(source.getOfloxacinMethod());
		target.setOfloxacinMic(source.getOfloxacinMic());
		target.setOfloxacinSusceptibility(source.getOfloxacinSusceptibility());
		target.setPenicillinMethod(source.getPenicillinMethod());
		target.setPenicillinMic(source.getPenicillinMic());
		target.setPenicillinSusceptibility(source.getPenicillinSusceptibility());
		target.setPretomanidMethod(source.getPretomanidMethod());
		target.setPretomanidMic(source.getPretomanidMic());
		target.setPretomanidSusceptibility(source.getPretomanidSusceptibility());
		target.setPyrazinamideMethod(source.getPyrazinamideMethod());
		target.setPyrazinamideMic(source.getPyrazinamideMic());
		target.setPyrazinamideSusceptibility(source.getPyrazinamideSusceptibility());
		target.setRifampicinMethod(source.getRifampicinMethod());
		target.setRifampicinMic(source.getRifampicinMic());
		target.setRifampicinSusceptibility(source.getRifampicinSusceptibility());
		target.setSpectinomycinMethod(source.getSpectinomycinMethod());
		target.setSpectinomycinMic(source.getSpectinomycinMic());
		target.setSpectinomycinSusceptibility(source.getSpectinomycinSusceptibility());
		target.setStreptomycinMethod(source.getStreptomycinMethod());
		target.setStreptomycinMic(source.getStreptomycinMic());
		target.setStreptomycinSusceptibility(source.getStreptomycinSusceptibility());
		target.setTetracyclineMethod(source.getTetracyclineMethod());
		target.setTetracyclineMic(source.getTetracyclineMic());
		target.setTetracyclineSusceptibility(source.getTetracyclineSusceptibility());
		target.setTrimethoprimSulfamethoxazoleMethod(source.getTrimethoprimSulfamethoxazoleMethod());
		target.setTrimethoprimSulfamethoxazoleMic(source.getTrimethoprimSulfamethoxazoleMic());
		target.setTrimethoprimSulfamethoxazoleSusceptibility(source.getTrimethoprimSulfamethoxazoleSusceptibility());

		target.setPseudonymized(source.isPseudonymized());
	}

	@Override
	public void fillInnerFromAdo(DrugSusceptibilityDto target, DrugSusceptibility source) {

		target.setAmikacinMethod(source.getAmikacinMethod());
		target.setAmikacinMic(source.getAmikacinMic());
		target.setAmikacinSusceptibility(source.getAmikacinSusceptibility());
		target.setAmpicillinMethod(source.getAmpicillinMethod());
		target.setAmpicillinMic(source.getAmpicillinMic());
		target.setAmpicillinSusceptibility(source.getAmpicillinSusceptibility());
		target.setAzithromycinMethod(source.getAzithromycinMethod());
		target.setAzithromycinMic(source.getAzithromycinMic());
		target.setAzithromycinSusceptibility(source.getAzithromycinSusceptibility());
		target.setBedaquilineMethod(source.getBedaquilineMethod());
		target.setBedaquilineMic(source.getBedaquilineMic());
		target.setBedaquilineSusceptibility(source.getBedaquilineSusceptibility());
		target.setCapreomycinMethod(source.getCapreomycinMethod());
		target.setCapreomycinMic(source.getCapreomycinMic());
		target.setCapreomycinSusceptibility(source.getCapreomycinSusceptibility());
		target.setCefiximeMethod(source.getCefiximeMethod());
		target.setCefiximeMic(source.getCefiximeMic());
		target.setCefiximeSusceptibility(source.getCefiximeSusceptibility());
		target.setCefotaximeMethod(source.getCefotaximeMethod());
		target.setCefotaximeMic(source.getCefotaximeMic());
		target.setCefotaximeSusceptibility(source.getCefotaximeSusceptibility());
		target.setCeftazidimeMethod(source.getCeftazidimeMethod());
		target.setCeftazidimeMic(source.getCeftazidimeMic());
		target.setCeftazidimeSusceptibility(source.getCeftazidimeSusceptibility());
		target.setCeftriaxoneMethod(source.getCeftriaxoneMethod());
		target.setCeftriaxoneMic(source.getCeftriaxoneMic());
		target.setCeftriaxoneSusceptibility(source.getCeftriaxoneSusceptibility());
		target.setCiprofloxacinMethod(source.getCiprofloxacinMethod());
		target.setCiprofloxacinMic(source.getCiprofloxacinMic());
		target.setCiprofloxacinSusceptibility(source.getCiprofloxacinSusceptibility());
		target.setClindamycinMethod(source.getClindamycinMethod());
		target.setClindamycinMic(source.getClindamycinMic());
		target.setClindamycinSusceptibility(source.getClindamycinSusceptibility());
		target.setClofazimineMethod(source.getClofazimineMethod());
		target.setClofazimineMic(source.getClofazimineMic());
		target.setClofazimineSusceptibility(source.getClofazimineSusceptibility());
		target.setDelamanidMethod(source.getDelamanidMethod());
		target.setDelamanidMic(source.getDelamanidMic());
		target.setDelamanidSusceptibility(source.getDelamanidSusceptibility());
		target.setErythromycinMethod(source.getErythromycinMethod());
		target.setErythromycinMic(source.getErythromycinMic());
		target.setErythromycinSusceptibility(source.getErythromycinSusceptibility());
		target.setEthambutolMethod(source.getEthambutolMethod());
		target.setEthambutolMic(source.getEthambutolMic());
		target.setEthambutolSusceptibility(source.getEthambutolSusceptibility());
		target.setEthionamideMethod(source.getEthionamideMethod());
		target.setEthionamideMic(source.getEthionamideMic());
		target.setEthionamideSusceptibility(source.getEthionamideSusceptibility());
		target.setGatifloxacinMethod(source.getGatifloxacinMethod());
		target.setGatifloxacinMic(source.getGatifloxacinMic());
		target.setGatifloxacinSusceptibility(source.getGatifloxacinSusceptibility());
		target.setGentamicinMethod(source.getGentamicinMethod());
		target.setGentamicinMic(source.getGentamicinMic());
		target.setGentamicinSusceptibility(source.getGentamicinSusceptibility());
		target.setIsoniazidMethod(source.getIsoniazidMethod());
		target.setIsoniazidMic(source.getIsoniazidMic());
		target.setIsoniazidSusceptibility(source.getIsoniazidSusceptibility());
		target.setKanamycinMethod(source.getKanamycinMethod());
		target.setKanamycinMic(source.getKanamycinMic());
		target.setKanamycinSusceptibility(source.getKanamycinSusceptibility());
		target.setLevofloxacinMethod(source.getLevofloxacinMethod());
		target.setLevofloxacinMic(source.getLevofloxacinMic());
		target.setLevofloxacinSusceptibility(source.getLevofloxacinSusceptibility());
		target.setLinezolidMethod(source.getLinezolidMethod());
		target.setLinezolidMic(source.getLinezolidMic());
		target.setLinezolidSusceptibility(source.getLinezolidSusceptibility());
		target.setMeropenemMethod(source.getMeropenemMethod());
		target.setMeropenemMic(source.getMeropenemMic());
		target.setMeropenemSusceptibility(source.getMeropenemSusceptibility());
		target.setMoxifloxacinMethod(source.getMoxifloxacinMethod());
		target.setMoxifloxacinMic(source.getMoxifloxacinMic());
		target.setMoxifloxacinSusceptibility(source.getMoxifloxacinSusceptibility());
		target.setOfloxacinMethod(source.getOfloxacinMethod());
		target.setOfloxacinMic(source.getOfloxacinMic());
		target.setOfloxacinSusceptibility(source.getOfloxacinSusceptibility());
		target.setPenicillinMethod(source.getPenicillinMethod());
		target.setPenicillinMic(source.getPenicillinMic());
		target.setPenicillinSusceptibility(source.getPenicillinSusceptibility());
		target.setPretomanidMethod(source.getPretomanidMethod());
		target.setPretomanidMic(source.getPretomanidMic());
		target.setPretomanidSusceptibility(source.getPretomanidSusceptibility());
		target.setPyrazinamideMethod(source.getPyrazinamideMethod());
		target.setPyrazinamideMic(source.getPyrazinamideMic());
		target.setPyrazinamideSusceptibility(source.getPyrazinamideSusceptibility());
		target.setRifampicinMethod(source.getRifampicinMethod());
		target.setRifampicinMic(source.getRifampicinMic());
		target.setRifampicinSusceptibility(source.getRifampicinSusceptibility());
		target.setSpectinomycinMethod(source.getSpectinomycinMethod());
		target.setSpectinomycinMic(source.getSpectinomycinMic());
		target.setSpectinomycinSusceptibility(source.getSpectinomycinSusceptibility());
		target.setStreptomycinMethod(source.getStreptomycinMethod());
		target.setStreptomycinMic(source.getStreptomycinMic());
		target.setStreptomycinSusceptibility(source.getStreptomycinSusceptibility());
		target.setTetracyclineMethod(source.getTetracyclineMethod());
		target.setTetracyclineMic(source.getTetracyclineMic());
		target.setTetracyclineSusceptibility(source.getTetracyclineSusceptibility());
		target.setTrimethoprimSulfamethoxazoleMethod(source.getTrimethoprimSulfamethoxazoleMethod());
		target.setTrimethoprimSulfamethoxazoleMic(source.getTrimethoprimSulfamethoxazoleMic());
		target.setTrimethoprimSulfamethoxazoleSusceptibility(source.getTrimethoprimSulfamethoxazoleSusceptibility());

		target.setPseudonymized(source.isPseudonymized());
	}

	@Override
	protected long getApproximateJsonSizeInBytes() {
		return 0;
	}
}
