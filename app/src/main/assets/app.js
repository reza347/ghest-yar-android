(function(){
  'use strict';
  var fa='۰۱۲۳۴۵۶۷۸۹', price=document.getElementById('price'), advance=document.getElementById('advance');
  var months=document.getElementById('months'), rates=document.querySelectorAll('.rate-pill');
  var selectedRate=null, result=null, timer=null;
  var results=document.getElementById('results'), error=document.getElementById('form-message');
  function toLatin(s){return String(s).replace(/[۰-۹]/g,function(c){return String(fa.indexOf(c));}).replace(/[٠-٩]/g,function(c){return String(c.charCodeAt(0)-1632);});}
  function digits(s){return toLatin(s).replace(/\D/g,'');}
  function toFa(s){return String(s).replace(/[0-9]/g,function(c){return fa[Number(c)];});}
  function format(s){return toFa(String(s).replace(/\B(?=(\d{3})+(?!\d))/g,'٬'));}
  function money(n){return Number.isFinite(n)?format(Math.round(n)):'—';}
  function err(s){error.textContent=s;error.classList.toggle('visible',!!s);}
  function notify(s){
    if(window.Android&&window.Android.toast){window.Android.toast(s);return;}
    var el=document.getElementById('toast');el.textContent=s;el.classList.add('show');
    if(timer)clearTimeout(timer);timer=setTimeout(function(){el.classList.remove('show');},2100);
  }
  function formatField(el){
    var count=digits(el.value.slice(0,el.selectionStart||0)).length;
    var raw=digits(el.value);
    var value=raw?format(raw):'';
    if(value!==el.value){
      el.value=value;
      var pos=0,n=0;
      while(pos<value.length&&n<count){if(/[۰-۹]/.test(value.charAt(pos)))n++;pos++;}
      el.setSelectionRange(pos,pos);
    }
  }
  [price,advance].forEach(function(field){
    field.value='';
    field.addEventListener('input',function(){formatField(field);err('');invalidate();});
  });
  var placeholder=months.querySelector('option');
  for(var i=1;i<=14;i++){
    var option=document.createElement('option');option.value=String(i);option.textContent=toFa(i)+' ماه';
    months.appendChild(option);
  }
  months.value='';
  function chooseRate(value){
    selectedRate=value;
    Array.prototype.forEach.call(rates,function(b){
      var active=Number(b.dataset.rate)===value;
      b.classList.toggle('selected',active);b.setAttribute('aria-pressed',String(active));
    });
    err('');invalidate();
  }
  Array.prototype.forEach.call(rates,function(b){b.addEventListener('click',function(){chooseRate(Number(b.dataset.rate));});});
  function invalidate(){
    if(!results.hidden){results.hidden=true;document.getElementById('share').disabled=true;document.getElementById('save').disabled=true;result=null;}
  }
  months.addEventListener('change',function(){err('');invalidate();});
  function validate(){
    if(!digits(price.value)){err('قیمت نقدی کالا را وارد کنید.');return null;}
    if(!digits(advance.value)){err('مبلغ پیش‌پرداخت را وارد کنید؛ برای بدون پیش‌پرداخت، صفر بزنید.');return null;}
    if(selectedRate===null){err('درصد سود ماهانه را انتخاب کنید.');return null;}
    if(!months.value){err('تعداد ماه‌های اقساط را انتخاب کنید.');return null;}
    var cash=Number(digits(price.value)),paid=Number(digits(advance.value)),n=Number(months.value);
    if(!Number.isSafeInteger(cash)||!Number.isSafeInteger(paid)||cash<=0||paid>cash||n<1||n>14){err('مبالغ معتبر وارد کنید؛ پیش‌پرداخت نباید از قیمت بیشتر باشد.');return null;}
    var remain=cash-paid,monthlyProfit=remain*selectedRate/100,totalProfit=monthlyProfit*n;
    var installmentSum=remain+totalProfit, installment=Math.round(installmentSum/n), grand=paid+installmentSum;
    if(!Number.isSafeInteger(Math.round(grand))){err('مبلغ واردشده بیش از حد مجاز است.');return null;}
    return {cash:cash,paid:paid,rate:selectedRate,months:n,remain:remain,monthlyProfit:monthlyProfit,totalProfit:totalProfit,installmentSum:installmentSum,installment:installment,grand:grand};
  }
  function put(id,n){document.getElementById(id).textContent=money(n);}
  document.getElementById('installment-form').addEventListener('submit',function(evt){
    evt.preventDefault();
    var r=validate();if(!r)return;
    result=r;err('');
    put('r-balance',r.remain);put('r-installment',r.installment);
    put('r-month-profit',r.monthlyProfit);put('r-total-profit',r.totalProfit);
    put('r-installment-sum',r.installmentSum);put('r-grand-total',r.grand);
    if(window.Android&&window.Android.hideKeyboard)window.Android.hideKeyboard();
    if(document.activeElement&&document.activeElement.blur)document.activeElement.blur();
    results.hidden=false;document.getElementById('share').disabled=false;document.getElementById('save').disabled=false;
  });
  function report(r){
    return 'گزارش محاسبه اقساط\n'
      +'قیمت نقدی کالا: '+money(r.cash)+' تومان\n'
      +'پیش‌پرداخت: '+money(r.paid)+' تومان\n'
      +'مانده بدهی: '+money(r.remain)+' تومان\n'
      +'درصد سود ماهانه: '+toFa(r.rate).replace('.','٫')+'٪\n'
      +'تعداد ماه‌های اقساط: '+toFa(r.months)+' ماه\n'
      +'مبلغ هر قسط: '+money(r.installment)+' تومان\n'
      +'مبلغ سود ماهیانه: '+money(r.monthlyProfit)+' تومان\n'
      +'میزان سود کلی: '+money(r.totalProfit)+' تومان\n'
      +'جمع مبلغ اقساط: '+money(r.installmentSum)+' تومان\n'
      +'جمع کل پرداختی: '+money(r.grand)+' تومان';
  }
  document.getElementById('share').addEventListener('click',function(){
    if(!result)return;
    if(window.Android&&window.Android.share)window.Android.share(report(result));
    else if(navigator.share)navigator.share({text:report(result)}).catch(function(){});
    else notify('اشتراک‌گذاری در دسترس نیست.');
  });
  document.getElementById('save').addEventListener('click',function(){
    if(!result)return;
    try{localStorage.setItem('ghestyar-last-result',JSON.stringify(result));notify('نتیجه روی گوشی ذخیره شد.');}
    catch(e){notify('ذخیره نتیجه ممکن نیست.');}
  });
  document.getElementById('reset').addEventListener('click',function(){
    price.value='';advance.value='';months.value='';selectedRate=null;
    Array.prototype.forEach.call(rates,function(b){b.classList.remove('selected');b.setAttribute('aria-pressed','false');});
    results.hidden=true;result=null;err('');
    document.getElementById('save').disabled=true;document.getElementById('share').disabled=true;
    if(document.activeElement&&document.activeElement.blur)document.activeElement.blur();
    if(window.Android&&window.Android.hideKeyboard)window.Android.hideKeyboard();
  });
})();