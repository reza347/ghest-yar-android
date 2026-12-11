(function () {
  'use strict';
  var price = document.getElementById('price');
  var advance = document.getElementById('advance');
  var months = document.getElementById('months');
  var rate = 5, result = null, toastTimer = null;
  var fa = '۰۱۲۳۴۵۶۷۸۹';
  function persian(value) { return String(value).replace(/[0-9]/g,function (v) { return fa[Number(v)]; }); }
  function latin(value) {
    return String(value).replace(/[۰-۹]/g,function(v) { return String(fa.indexOf(v)); })
      .replace(/[٠-٩]/g,function(v) { return String(v.charCodeAt(0)-1632); });
  }
  function clean(value) { return latin(value).replace(/[^0-9]/g,''); }
  function number(value) {
    if (!isFinite(value)) return '—';
    return persian(String(Math.round(value)).replace(/\B(?=(\d{3})+(?!\d))/g,','));
  }
  function decimal(value) { return persian(Number(value).toFixed(1)).replace('.', '٫'); }
  function notify(message) {
    if (window.Android && window.Android.toast) { window.Android.toast(message); return; }
    var t = document.getElementById('toast');
    t.textContent = message; t.classList.add('visible');
    if (toastTimer) clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { t.classList.remove('visible'); },2300);
  }
  function formatInput(field) {
    var before = field.value, index = field.selectionStart || 0;
    var digitCount = clean(before.substring(0,index)).length;
    var num = clean(before);
    var formatted = num.length ? persian(num.replace(/\B(?=(\d{3})+(?!\d))/g,',')) : '';
    if (field.value !== formatted) {
      field.value = formatted;
      var pos = 0, digitSeen = 0;
      while (pos < formatted.length && digitSeen < digitCount) {
        if (/[۰-۹0-9]/.test(formatted.charAt(pos))) digitSeen++;
        pos++;
      }
      field.setSelectionRange(pos,pos);
    }
  }
  [price,advance].forEach(function (field) {
    field.addEventListener('input',function () { formatInput(field); });
    field.addEventListener('focus',function () { field.select(); });
  });
  for (var m = 1; m <= 14; m++) {
    var o = document.createElement('option');
    o.value = String(m); o.textContent = persian(m) + ' ماه'; months.appendChild(o);
  }
  function setRate(value) {
    rate = Math.max(4,Math.min(6,Math.round(Number(value)*2)/2));
    document.getElementById('rate-display').textContent = decimal(rate) + '٪';
    [].forEach.call(document.querySelectorAll('.rate-pill'),function(p){
      var active = Number(p.getAttribute('data-rate')) === rate;
      p.classList.toggle('selected',active);
      var tick = p.querySelector('.rate-tick');
      if (active && !tick) {
        var i = document.createElement('span'); i.className = 'rate-tick';
        i.textContent = '✓'; p.insertBefore(i,p.firstChild);
      } else if (!active && tick) tick.remove();
    });
  }
  [].forEach.call(document.querySelectorAll('.rate-pill'),function (pill) {
    pill.addEventListener('click',function () { setRate(pill.getAttribute('data-rate')); });
  });
  document.getElementById('plus-rate').addEventListener('click',function(){setRate(rate+.5);});
  document.getElementById('minus-rate').addEventListener('click',function(){setRate(rate-.5);});
  function readForm() {
    var cashText=clean(price.value), advanceText=clean(advance.value);
    if (!cashText || !advanceText) {notify('لطفاً قیمت و پیش‌پرداخت را وارد کنید');return null;}
    var cash=Number(cashText), paid=Number(advanceText), m=Number(months.value);
    if (!Number.isSafeInteger(cash) || !Number.isSafeInteger(paid) || cash < 0 || paid < 0 || paid > cash) {
      notify('پیش‌پرداخت نباید از قیمت کالا بیشتر باشد');return null;
    }
    var balance=cash-paid;
    var monthProfit=Math.round(balance * (rate*10) / 1000);
    var profitTotal=Math.round(balance * (rate*10) * m / 1000);
    var installmentTotal=balance+profitTotal;
    var installment=Math.round(installmentTotal/m);
    var grand=cash+profitTotal;
    return {cash:cash,paid:paid,rate:rate,months:m,balance:balance,monthProfit:monthProfit,
      profitTotal:profitTotal,installmentTotal:installmentTotal,installment:installment,grand:grand};
  }
  function setText(id,value){document.getElementById(id).textContent=value;}
  function showResult(r) {
    setText('sum-price',number(r.cash));setText('sum-advance',number(r.paid));
    setText('sum-remain',number(r.balance));setText('sum-rate',decimal(r.rate)+'٪');
    setText('sum-months',persian(r.months)+' ماه');
    setText('res-installment',number(r.installment));
    setText('res-monthprofit',number(r.monthProfit));setText('res-totalprofit',number(r.profitTotal));
    setText('res-sum',number(r.installmentTotal));setText('res-overall',number(r.grand));
    price.blur();advance.blur();
    if (window.Android && window.Android.hideKeyboard) window.Android.hideKeyboard();
    document.getElementById('entry-screen').classList.remove('show');
    document.getElementById('result-screen').classList.add('show');
  }
  document.getElementById('calculate').addEventListener('click',function () {
    var r=readForm();if (!r) return;result=r;showResult(r);
  });
  function goBack() {
    if (document.getElementById('result-screen').classList.contains('show')) {
      document.getElementById('result-screen').classList.remove('show');
      document.getElementById('entry-screen').classList.add('show');
      return true;
    }
    return false;
  }
  window.__goBack=goBack;
  document.getElementById('back').addEventListener('click',goBack);
  function persistDraft() {
    try {localStorage.setItem('ghestyar-draft',JSON.stringify({
      cash:clean(price.value),paid:clean(advance.value),rate:rate,months:months.value
    }));return true;} catch (err) {return false;}
  }
  document.getElementById('save-draft').addEventListener('click',function(){
    notify(persistDraft()?'پیش‌نویس ذخیره شد':'ذخیره‌سازی در دسترس نیست');
  });
  document.getElementById('reset').addEventListener('click',function () {
    price.value='';advance.value='';months.value='6';setRate(5);
    result=null;try {localStorage.removeItem('ghestyar-draft');}catch(e){}
    notify('اطلاعات پاک شد');
  });
  function reportText(r) {
    return 'گزارش محاسبه اقساط\n'
      + 'قیمت نقدی کالا: '+number(r.cash)+' تومان\n'
      + 'پیش‌پرداخت: '+number(r.paid)+' تومان\n'
      + 'مانده بدهی: '+number(r.balance)+' تومان\n'
      + 'سود ماهانه: '+decimal(r.rate)+'٪\n'
      + 'تعداد اقساط: '+persian(r.months)+' ماه\n'
      + 'مبلغ هر قسط: '+number(r.installment)+' تومان\n'
      + 'مبلغ سود ماهیانه: '+number(r.monthProfit)+' تومان\n'
      + 'میزان سود کلی: '+number(r.profitTotal)+' تومان\n'
      + 'جمع مبلغ اقساط: '+number(r.installmentTotal)+' تومان\n'
      + 'جمع کل پرداختی: '+number(r.grand)+' تومان';
  }
  document.getElementById('save-result').addEventListener('click',function () {
    if (!result) return;
    try {
      localStorage.setItem('ghestyar-last-result',JSON.stringify(result));
      notify('نتیجه روی گوشی ذخیره شد');
    }catch(e){notify('ذخیره‌سازی در دسترس نیست');}
  });
  document.getElementById('share-result').addEventListener('click',function () {
    if (!result) return;
    if (window.Android && window.Android.share) window.Android.share(reportText(result));
    else notify('اشتراک‌گذاری در این دستگاه در دسترس نیست');
  });
  try {
    var old=localStorage.getItem('ghestyar-draft');
    if (old) {
      var draft=JSON.parse(old);
      if (draft && draft.cash) price.value=persian(draft.cash.replace(/\B(?=(\d{3})+(?!\d))/g,','));
      if (draft && draft.paid) advance.value=persian(draft.paid.replace(/\B(?=(\d{3})+(?!\d))/g,','));
      if (draft && draft.months >= 1 && draft.months <= 14) months.value=String(draft.months);
      if (draft && draft.rate) setRate(draft.rate);
    } else {price.value='۱۰۰,۰۰۰,۰۰۰';advance.value='۴۰,۰۰۰,۰۰۰';months.value='6';setRate(5);}
  } catch(e) {months.value='6';setRate(5);}
})();
