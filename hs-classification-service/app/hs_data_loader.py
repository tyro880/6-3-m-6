import os
import pandas as pd
from typing import Optional

from .config import settings


class HsDataLoader:
    def __init__(self):
        self.hs_data: Optional[pd.DataFrame] = None

    def load(self) -> pd.DataFrame:
        if self.hs_data is not None:
            return self.hs_data

        data_path = settings.hs_data_path
        if not os.path.exists(data_path):
            self.hs_data = self._get_sample_data()
        else:
            self.hs_data = pd.read_csv(data_path, dtype={"hs_code": str})

        return self.hs_data

    def _get_sample_data(self) -> pd.DataFrame:
        sample_data = [
            {"hs_code": "8471300000", "description_cn": "便携式自动数据处理设备", "description_en": "Portable automatic data processing machines"},
            {"hs_code": "8471410000", "description_cn": "其他自动数据处理设备", "description_en": "Other automatic data processing machines"},
            {"hs_code": "8517120000", "description_cn": "蜂窝网络或其他无线网络的电话机", "description_en": "Telephones for cellular networks or wireless networks"},
            {"hs_code": "8528720000", "description_cn": "彩色电视接收装置", "description_en": "Color television receivers"},
            {"hs_code": "6110200000", "description_cn": "棉制针织或钩编套头衫", "description_en": "Jerseys, pullovers of cotton, knitted"},
            {"hs_code": "6203420000", "description_cn": "棉制男式长裤", "description_en": "Men's trousers of cotton"},
            {"hs_code": "6204620000", "description_cn": "棉制女式长裤", "description_en": "Women's trousers of cotton"},
            {"hs_code": "6403990000", "description_cn": "其他皮革制面的鞋靴", "description_en": "Other footwear with outer soles of leather"},
            {"hs_code": "3304990000", "description_cn": "其他美容或化妆品", "description_en": "Other beauty or make-up preparations"},
            {"hs_code": "3401110000", "description_cn": "盥洗用皂及有机表面活性产品", "description_en": "Soap for toilet use"},
            {"hs_code": "0901110000", "description_cn": "未焙炒未浸除咖啡因的咖啡", "description_en": "Coffee, not roasted, not decaffeinated"},
            {"hs_code": "0902100000", "description_cn": "绿茶", "description_en": "Green tea"},
            {"hs_code": "2204210000", "description_cn": "小包装鲜葡萄酿造的酒", "description_en": "Wine of fresh grapes, in containers of 2L or less"},
            {"hs_code": "8703230000", "description_cn": "1500-3000cc汽油型小客车", "description_en": "Motor cars with spark-ignition engine 1500-3000cc"},
            {"hs_code": "8711200000", "description_cn": "50-250cc摩托车", "description_en": "Motorcycles with reciprocating piston engine 50-250cc"},
            {"hs_code": "9403300000", "description_cn": "办公室用木家具", "description_en": "Wooden furniture for offices"},
            {"hs_code": "9401610000", "description_cn": "装软垫的木框架坐具", "description_en": "Upholstered seats with wooden frames"},
            {"hs_code": "8418100000", "description_cn": "冷藏冷冻组合机", "description_en": "Combined refrigerator-freezers"},
            {"hs_code": "8450110000", "description_cn": "全自动洗衣机", "description_en": "Fully-automatic household washing machines"},
            {"hs_code": "8516310000", "description_cn": "电吹风机", "description_en": "Hair dryers"},
            {"hs_code": "7108120000", "description_cn": "非货币用未锻造金", "description_en": "Gold in unwrought forms, non-monetary"},
            {"hs_code": "7113110000", "description_cn": "银首饰及其零件", "description_en": "Articles of jewellery of silver"},
            {"hs_code": "4202110000", "description_cn": "皮革面的衣箱", "description_en": "Trunks with outer surface of leather"},
            {"hs_code": "4202210000", "description_cn": "皮革面的手提包", "description_en": "Handbags with outer surface of leather"},
            {"hs_code": "0201100000", "description_cn": "鲜或冷的带骨牛肉", "description_en": "Fresh or chilled bovine carcasses"},
            {"hs_code": "0303110000", "description_cn": "冻红大马哈鱼", "description_en": "Frozen sockeye salmon"},
            {"hs_code": "1006300000", "description_cn": "半精或精碾米", "description_en": "Semi-milled or wholly milled rice"},
            {"hs_code": "1001190000", "description_cn": "其他硬粒小麦", "description_en": "Other durum wheat"},
            {"hs_code": "2709000000", "description_cn": "石油原油", "description_en": "Petroleum oils, crude"},
            {"hs_code": "2711110000", "description_cn": "液化天然气", "description_en": "Liquefied natural gas"},
        ]
        return pd.DataFrame(sample_data)


hs_data_loader = HsDataLoader()
